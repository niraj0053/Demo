package com.integra.customermgmt.integration.support;

import java.io.IOException;
import java.net.URI;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

import javax.sql.DataSource;

import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.admin.NewTopic;
import org.junit.jupiter.api.AfterEach;
import org.mockserver.client.MockServerClient;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.aop.AopAutoConfiguration;
import org.springframework.boot.autoconfigure.context.ConfigurationPropertiesAutoConfiguration;
import org.springframework.boot.autoconfigure.context.PropertyPlaceholderAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceTransactionManagerAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.JdbcTemplateAutoConfiguration;
import org.springframework.boot.autoconfigure.transaction.TransactionAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.kafka.config.KafkaListenerEndpointRegistry;
import org.springframework.kafka.listener.MessageListenerContainer;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;
import org.testcontainers.containers.MockServerContainer;
import org.testcontainers.containers.Network;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.ToxiproxyContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.utility.DockerImageName;

import com.integra.common.infrastrure.GeoLocation.GeoLocation;
import com.integra.common.infrastrure.exception.GlobalExceptionHandlerService;
import com.integra.common.infrastrure.presistence.JDBCQueryExecutor;
import com.integra.common.infrastrure.utils.CSVParserUtils;
import com.integra.customermgmt.infrastructure.services.RestProgramManagerService;

import eu.rekawek.toxiproxy.Proxy;
import eu.rekawek.toxiproxy.ToxiproxyClient;
import eu.rekawek.toxiproxy.model.Toxic;
import eu.rekawek.toxiproxy.model.ToxicDirection;

import static org.awaitility.Awaitility.await;

/**
 * Shared base of every customerMgmt integration test.
 *
 * Containers are started once per JVM (singleton-container pattern) and reused by every test class:
 * PostgreSQL (schema from {@link IntegrationTestSchema}, a trimmed copy of
 * {@code infrastructure/db/db-scripts/customerMgmt/customerMgmt_dump_v8.sql}, then every script in
 * {@code src/main/resources/db/migration}), Toxiproxy in front of PostgreSQL on the same network (the
 * application datasource points at the proxy so DB faults can be injected), MockServer for the
 * program-manager REST service, and Kafka for the CustomFieldChanged search-key listener.
 *
 * The Spring context ({@link IntegrationTestContext}) component-scans customerMgmt without the web layer
 * (resources, web services, WebConfig), so every application service, domain service, JDBC repository,
 * REST client and Kafka listener is the real bean. Nothing is mocked: the notification sink is the real
 * JDBC outbox ({@code notification.publish.sink=db}), as in production.
 */
@SpringBootTest(
        classes = AbstractIntegrationTest.IntegrationTestContext.class,
        webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = {
                // production logs to /app/logs, which does not exist on a build machine
                "logging.file.name=",
                "KAFKA_LOG_LEVEL=WARN",
                "kafka.consumer.concurrency=1",
                "KAFKA_CONSUMER_CONCURRENCY=1",
                // events go to the transactional outbox table, as in production
                "notification.publish.sink=db",
                "NOTIFICATION_SINK=db",
                "LOGGING_FUNCTION_TRACE=false",
                "LOGGING_FUNCTION_ARG_TRACE=false",
                "LISTEN_PORT=0",
                "METRICS_ENABLED=false",
                "BEAN_ENABLED=false",
                "iWALLET_VERSION=integration-test",
                // small pool; connection-timeout shortened from the production 5000 ms so DB faults
                // surface fast (statement_timeout 1s from connection-init-sql is kept)
                "spring.datasource.hikari.minimum-idle=1",
                "spring.datasource.hikari.maximum-pool-size=5",
                "spring.datasource.hikari.connection-timeout=" + AbstractIntegrationTest.DB_CONNECTION_TIMEOUT_MS
        })
public abstract class AbstractIntegrationTest {

    /** Hikari connection-timeout (ms) used by the integration tier. */
    public static final int DB_CONNECTION_TIMEOUT_MS = 2_000;

    /** Client-side JDBC socket timeout (s): a Toxiproxy latency toxic surfaces as an error. */
    public static final int JDBC_SOCKET_TIMEOUT_S = 3;

    /** Toxiproxy latency (ms) used by the DB connection-timeout tests; exceeds every DB timeout above. */
    public static final int DB_LATENCY_MS = 6_000;

    /** Guard for assertTimeoutPreemptively in DB / upstream timeout tests. */
    public static final Duration HUNG_TEST_GUARD = Duration.ofSeconds(30);

    /**
     * Delay (ms) used by the external-service timeout tests. The WebClient used by
     * RestProgramManagerService configures no connect or response timeout, so this is long enough to be
     * observable but short enough to keep the suite fast.
     */
    public static final int UPSTREAM_DELAY_MS = 2_000;

    /** Host:port hard-coded in RestProgramManagerService. */
    public static final String PROGRAM_MNGR_HARDCODED_AUTHORITY = "programmngr-service:8080";

    /** Topic the CustomFieldChanged search-key listener consumes (the outbox routes by event_type). */
    public static final String CUSTOM_FIELD_CHANGED_TOPIC =
            "com.integra.customermgmt.domain.model.KYC.Person.CustomFieldChanged";

    /** Id of the KafkaCustomFieldChangedListener container. */
    public static final String CUSTOM_FIELD_CHANGED_LISTENER_ID = "customermgmt.CustomFieldChanged";

    private static final String MIGRATIONS = "classpath*:db/migration/*.sql";
    private static final String POSTGRES_ALIAS = "postgres";
    private static final int TOXIPROXY_PORT = 8666;
    private static final Duration CONTAINER_STARTUP_TIMEOUT = Duration.ofMinutes(3);

    protected static final Network NETWORK = Network.newNetwork();

    protected static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>(DockerImageName.parse("postgres:15").asCompatibleSubstituteFor("postgres"))
                    .withDatabaseName("customermgmt_it")
                    .withUsername("test")
                    .withPassword("test")
                    .withNetwork(NETWORK)
                    .withNetworkAliases(POSTGRES_ALIAS)
                    .withStartupTimeout(CONTAINER_STARTUP_TIMEOUT);

    protected static final ToxiproxyContainer TOXIPROXY =
            new ToxiproxyContainer(DockerImageName.parse("ghcr.io/shopify/toxiproxy:2.5.0"))
                    .withNetwork(NETWORK)
                    .withStartupTimeout(CONTAINER_STARTUP_TIMEOUT);

    protected static final MockServerContainer MOCK_SERVER =
            new MockServerContainer(DockerImageName.parse("mockserver/mockserver:5.15.0"))
                    .withEnv("MOCKSERVER_LOG_LEVEL", "WARN")
                    // WARN suppresses the "started on port" line the default wait strategy matches
                    .waitingFor(Wait.forListeningPort().withStartupTimeout(CONTAINER_STARTUP_TIMEOUT));

    protected static final KafkaContainer KAFKA =
            new KafkaContainer(DockerImageName.parse("apache/kafka:4.1.0"))
                    .withStartupTimeout(CONTAINER_STARTUP_TIMEOUT);

    protected static final Proxy POSTGRES_PROXY;
    protected static final MockServerClient MOCK_SERVER_CLIENT;

    protected static final HostAndPort POSTGRES_ADDRESS;
    protected static final HostAndPort TOXIPROXY_DB_ADDRESS;
    protected static final HostAndPort MOCK_SERVER_ADDRESS;

    static {
        // Hikari skips its liveness check for connections used in the last 500 ms; with 0 every borrowed
        // connection is validated, so connections killed by a Toxiproxy fault are evicted on the next
        // borrow and the "pool recovers" assertions are deterministic
        System.setProperty("com.zaxxer.hikari.aliveBypassWindowMs", "0");

        POSTGRES.start();
        TOXIPROXY.start();
        MOCK_SERVER.start();
        KAFKA.start();

        POSTGRES_ADDRESS = reachable(POSTGRES, 5432);
        TOXIPROXY_DB_ADDRESS = reachable(TOXIPROXY, TOXIPROXY_PORT);
        HostAndPort toxiproxyControl = reachable(TOXIPROXY, 8474);
        MOCK_SERVER_ADDRESS = reachable(MOCK_SERVER, MockServerContainer.PORT);

        applySchemaAndMigrations();
        createListenerTopic();
        try {
            ToxiproxyClient toxiproxyClient = new ToxiproxyClient(toxiproxyControl.host(), toxiproxyControl.port());
            POSTGRES_PROXY = toxiproxyClient.createProxy("postgres", "0.0.0.0:" + TOXIPROXY_PORT, POSTGRES_ALIAS + ":5432");
        } catch (IOException e) {
            throw new IllegalStateException("could not create the Toxiproxy proxy for Postgres", e);
        }
        MOCK_SERVER_CLIENT = new MockServerClient(MOCK_SERVER_ADDRESS.host(), MOCK_SERVER_ADDRESS.port());
        if (!MOCK_SERVER_CLIENT.hasStarted(60, 500, TimeUnit.MILLISECONDS)) {
            throw new IllegalStateException("MockServer did not start at " + MOCK_SERVER_ADDRESS);
        }
    }

    /** host:port pair. */
    public record HostAndPort(String host, int port) {
        public String url() {
            return "http://" + host + ":" + port;
        }
    }

    /**
     * Address to reach a container port from the test JVM: the container's bridge IP when it is routable
     * from the host (Linux), otherwise the published port.
     */
    private static HostAndPort reachable(org.testcontainers.containers.GenericContainer<?> container, int internalPort) {
        for (var network : container.getContainerInfo().getNetworkSettings().getNetworks().values()) {
            String ip = network.getIpAddress();
            if (ip == null || ip.isEmpty()) {
                continue;
            }
            try (java.net.Socket socket = new java.net.Socket()) {
                socket.connect(new java.net.InetSocketAddress(ip, internalPort), 1000);
                return new HostAndPort(ip, internalPort);
            } catch (IOException notRoutable) {
                // fall through to the next network / the published port
            }
        }
        return new HostAndPort(container.getHost(), container.getMappedPort(internalPort));
    }

    @DynamicPropertySource
    static void registerContainerProperties(DynamicPropertyRegistry registry) {
        // application datasource goes through Toxiproxy, never straight to Postgres
        registry.add("spring.datasource.url", () -> String.format(
                "jdbc:postgresql://%s:%d/%s?socketTimeout=%d",
                TOXIPROXY_DB_ADDRESS.host(), TOXIPROXY_DB_ADDRESS.port(),
                POSTGRES.getDatabaseName(), JDBC_SOCKET_TIMEOUT_S));
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);

        // producer, admin and listener containers talk to the Kafka container
        registry.add("kafka.bootstrap-server", KAFKA::getBootstrapServers);
        registry.add("KAFKA_SERVER", KAFKA::getBootstrapServers);

        // configurable REST hosts (remoteResources.yml) point at MockServer; not called by the in-scope methods
        registry.add("bank-service.host", MOCK_SERVER_ADDRESS::url);
        registry.add("cso-service.host", MOCK_SERVER_ADDRESS::url);
    }

    /** Application datasource (through Toxiproxy). */
    @Autowired
    protected DataSource dataSource;

    @Autowired
    private KafkaListenerEndpointRegistry kafkaListenerEndpointRegistry;

    /** MockServer client for stubbing and verifying outbound calls. */
    protected final MockServerClient mockServerClient = MOCK_SERVER_CLIENT;

    /** JdbcTemplate straight to Postgres (bypassing Toxiproxy), so seeding and assertions work while a toxic is active. */
    protected final JdbcTemplate jdbc = new JdbcTemplate(new DriverManagerDataSource(
            directJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword()));

    /** JDBC URL straight to Postgres (no Toxiproxy). */
    protected static String directJdbcUrl() {
        return String.format("jdbc:postgresql://%s:%d/%s",
                POSTGRES_ADDRESS.host(), POSTGRES_ADDRESS.port(), POSTGRES.getDatabaseName());
    }

    /**
     * TransactionTemplate over a DataSourceTransactionManager on the application DataSource; stands in for
     * the production {@code @Transactional} boundary of a caller.
     */
    protected TransactionTemplate transactionTemplate() {
        return new TransactionTemplate(new DataSourceTransactionManager(dataSource));
    }

    /** JdbcTemplate on the application DataSource: inside a running transaction it sees uncommitted writes. */
    protected JdbcTemplate applicationJdbc() {
        return new JdbcTemplate(dataSource);
    }

    /** Runs the action inside a fresh transaction. */
    protected void inTransaction(Runnable action) {
        transactionTemplate().executeWithoutResult(status -> action.run());
    }

    /** Runs the action inside a fresh transaction and returns its result. */
    protected <T> T inTransaction(Supplier<T> action) {
        return transactionTemplate().execute(status -> action.get());
    }

    /** Cuts every connection through the Postgres proxy (connection reset). */
    protected void cutDatabaseConnection() throws IOException {
        POSTGRES_PROXY.disable();
    }

    /** Adds a downstream latency toxic on the Postgres proxy. */
    protected void addDatabaseLatency(long latencyMs) throws IOException {
        POSTGRES_PROXY.toxics().latency("db-latency", ToxicDirection.DOWNSTREAM, latencyMs);
    }

    /** Removes every toxic and re-enables the Postgres proxy. */
    protected void healDatabaseConnection() throws IOException {
        for (Toxic toxic : POSTGRES_PROXY.toxics().getAll()) {
            toxic.remove();
        }
        POSTGRES_PROXY.enable();
    }

    /** Waits until the CustomFieldChanged listener has partitions assigned, so a relayed record is consumed. */
    protected void awaitCustomFieldChangedListenerAssigned() {
        MessageListenerContainer container =
                kafkaListenerEndpointRegistry.getListenerContainer(CUSTOM_FIELD_CHANGED_LISTENER_ID);
        if (container == null) {
            throw new IllegalStateException("listener container " + CUSTOM_FIELD_CHANGED_LISTENER_ID + " not found");
        }
        await().atMost(Duration.ofSeconds(60)).until(() -> {
            var assigned = container.getAssignedPartitions();
            return assigned != null && !assigned.isEmpty();
        });
    }

    @AfterEach
    void resetInfrastructure() throws IOException {
        healDatabaseConnection();
        mockServerClient.reset();
    }

    private static void applySchemaAndMigrations() {
        try (Connection connection = DriverManager.getConnection(
                directJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword())) {
            try (var statement = connection.createStatement()) {
                statement.execute(IntegrationTestSchema.DDL);
            }
            Resource[] migrations = new PathMatchingResourcePatternResolver().getResources(MIGRATIONS);
            List<Resource> ordered = new ArrayList<>(Arrays.asList(migrations));
            ordered.sort(Comparator.comparing(r -> String.valueOf(r.getFilename())));
            for (Resource migration : ordered) {
                ScriptUtils.executeSqlScript(connection, migration);
            }
            try (var statement = connection.createStatement()) {
                statement.execute(IntegrationTestSchema.OUTBOX_FAILURE_TRIGGER);
            }
        } catch (SQLException | IOException e) {
            throw new IllegalStateException("could not apply the schema to the test database", e);
        }
    }

    /**
     * The listener reads with auto.offset.reset=latest; creating its topic before the context starts lets
     * it get its partition at startup instead of after a metadata refresh.
     */
    private static void createListenerTopic() {
        try (AdminClient admin = AdminClient.create(Map.of(
                AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, KAFKA.getBootstrapServers()))) {
            admin.createTopics(List.of(new NewTopic(CUSTOM_FIELD_CHANGED_TOPIC, 1, (short) 1))).all().get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("interrupted while creating the listener topic", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("could not create the listener topic", e);
        }
    }

    /**
     * Rewrites the authority of requests sent to the host RestProgramManagerService hard-codes so they reach
     * MockServer. Path, query and headers stay untouched.
     */
    static ExchangeFilterFunction hardcodedHostToMockServer() {
        return ExchangeFilterFunction.ofRequestProcessor(request -> {
            URI url = request.url();
            if (PROGRAM_MNGR_HARDCODED_AUTHORITY.equals(url.getAuthority())) {
                URI rewritten = UriComponentsBuilder.fromUri(url)
                        .host(MOCK_SERVER_ADDRESS.host())
                        .port(MOCK_SERVER_ADDRESS.port())
                        .build(true)
                        .toUri();
                return reactor.core.publisher.Mono.just(ClientRequest.from(request).url(rewritten).build());
            }
            return reactor.core.publisher.Mono.just(request);
        });
    }

    /**
     * Spring context of the integration tier: the whole customerMgmt service minus the web layer (resources,
     * web services, WebConfig) and the application entry point.
     */
    @Configuration(proxyBeanMethods = false)
    @ImportAutoConfiguration({
            PropertyPlaceholderAutoConfiguration.class,
            ConfigurationPropertiesAutoConfiguration.class,
            DataSourceAutoConfiguration.class,
            JdbcTemplateAutoConfiguration.class,
            DataSourceTransactionManagerAutoConfiguration.class,
            TransactionAutoConfiguration.class,
            AopAutoConfiguration.class
    })
    @EnableAspectJAutoProxy(proxyTargetClass = true)
    @ComponentScan(
            basePackages = "com.integra.customermgmt",
            excludeFilters = @ComponentScan.Filter(
                    type = FilterType.REGEX,
                    pattern = {
                            "com\\.integra\\.customermgmt\\.integration\\..*",
                            "com\\.integra\\.customermgmt\\.ports\\.adapter\\.resources\\..*",
                            "com\\.integra\\.customermgmt\\.ports\\.adapter\\.services\\..*",
                            "com\\.integra\\.customermgmt\\.config\\.WebConfig"
                    }))
    // the non-web components of the common module the context needs
    @Import({ JDBCQueryExecutor.class, CSVParserUtils.class, GeoLocation.class, GlobalExceptionHandlerService.class })
    public static class IntegrationTestContext {

        /**
         * RestProgramManagerService hard-codes its upstream host (programmngr-service:8080), so no property
         * can point it at MockServer. This post-processor swaps it for the same production class built on a
         * plain WebClient builder plus a filter that only rewrites the authority to MockServer.
         */
        @Bean
        static BeanPostProcessor hardcodedHostRedirector() {
            return new BeanPostProcessor() {
                @Override
                public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
                    if (bean instanceof RestProgramManagerService) {
                        return new RestProgramManagerService(WebClient.builder().filter(hardcodedHostToMockServer()));
                    }
                    return bean;
                }
            };
        }
    }
}
