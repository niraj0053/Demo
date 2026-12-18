package com.integra.customermgmt.config.ports.adapter.messaging;

import com.integra.common.infrastrure.exception.GlobalExceptionHandlerService;
import com.integra.customermgmt.config.appilcation.ApplicationConfig;
import com.integra.customermgmt.config.infrastructure.serializer.SerializerConfig;
import com.integra.customermgmt.ports.adapter.messaging.kafka.KafkaCustomFieldChangedListener;
import com.integra.customermgmt.ports.adapter.messaging.kafka.KafkaGroupDomainConfigListener;
import com.integra.customermgmt.ports.adapter.messaging.kafka.KafkaKycDocumentCreatedListener;
import com.integra.customermgmt.ports.adapter.messaging.kafka.KafkaMerchantRegisteredListener;
import com.integra.customermgmt.ports.adapter.messaging.kafka.KafkaPersonRegisteredListener;
import com.integra.customermgmt.ports.adapter.messaging.kafka.KafkaProgramManagerAddedListener;
import com.integra.customermgmt.ports.adapter.messaging.kafka.KafkaStatusChangedToSuccessListener;
import java.util.HashMap;
import java.util.Map;
import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.PropertySource;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.annotation.EnableKafkaRetryTopic;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.KafkaAdmin;
import org.springframework.kafka.listener.ContainerProperties;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

/**
 * MessagingConfig
 */
@Configuration
@EnableKafka
@EnableRetry
@EnableKafkaRetryTopic
@Import({ SerializerConfig.class, ApplicationConfig.class })
@PropertySource("classpath:application.properties")
public class MessagingConfig {

    @Value("${kafka.bootstrap-server}")
    String bootstrapServer;

    @Value("${kafka.consumer.concurrency}")
    Integer consumerConcurrency;

    @Autowired
    SerializerConfig aSerializerConfig;

    @Autowired
    ApplicationConfig anApplicationConfig;

    @Autowired
    GlobalExceptionHandlerService exceptionHandlerService;

    @Bean
    public KafkaAdmin kafkaAdmin() {
        Map<String, Object> configs = new HashMap<>();
        configs.put(
            AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG,
            bootstrapServer
        );
        return new KafkaAdmin(configs);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<
        String,
        String
    > kafkaListenerContainerFactory(
        ConsumerFactory<String, String> consumerFactory
    ) {
        ConcurrentKafkaListenerContainerFactory<String, String> factory =
            new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory);
        factory.setConcurrency(consumerConcurrency); // Set the number of consumer threads
        factory
            .getContainerProperties()
            .setAckMode(ContainerProperties.AckMode.RECORD);
        return factory;
    }

    @Bean
    public ConsumerFactory<String, String> consumerFactory() {
        return new DefaultKafkaConsumerFactory<>(consumerProps());
    }

    private Map<String, Object> consumerProps() {
        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServer);
        props.put(
            ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG,
            StringDeserializer.class
        );
        props.put(
            ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG,
            StringDeserializer.class
        );
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "latest");
        props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);
        props.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, 5000);
        props.put(ConsumerConfig.RECONNECT_BACKOFF_MS_CONFIG, 1000);
        props.put(ConsumerConfig.RECONNECT_BACKOFF_MAX_MS_CONFIG, 10000);
        return props;
    }
    // Spring Kafka uses a TaskScheduler internally to handle:
    // Delayed retries for retryable topics.
    // Backoff strategies when retrying fails.
    // Partition pausing/resuming logic during retry.
    @Bean
    public ThreadPoolTaskScheduler taskScheduler() {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(4);
        scheduler.setThreadNamePrefix("kafka-retry-");
        scheduler.initialize();
        return scheduler;
    }

    @Bean
    public KafkaPersonRegisteredListener kafkaPersonRegisteredListener() {
        return new KafkaPersonRegisteredListener(
            anApplicationConfig.kycApplicationServices(),
            exceptionHandlerService
        );
    }

    @Bean
    public KafkaStatusChangedToSuccessListener kafkaStatusChangedToSuccessListener() {
        return new KafkaStatusChangedToSuccessListener(
            anApplicationConfig.personApplicationServices(),
            exceptionHandlerService
        );
    }

    @Bean
    public KafkaMerchantRegisteredListener kafkaMerchantRegisteredListener() {
        return new KafkaMerchantRegisteredListener(
            anApplicationConfig.merchantApplicationServices(),
            exceptionHandlerService
        );
    }

    @Bean
    public KafkaGroupDomainConfigListener kafkaGroupDomainConfigListener() {
        return new KafkaGroupDomainConfigListener(
            anApplicationConfig.groupDomainConfigurationApplicationService(),
            exceptionHandlerService
        );
    }

    @Bean
    public KafkaKycDocumentCreatedListener kafkaKycDocumentCreatedListener() {
        return new KafkaKycDocumentCreatedListener(
            anApplicationConfig.kycApplicationServices(),
            exceptionHandlerService
        );
    }

    @Bean
    public KafkaProgramManagerAddedListener kafkaProgramManagerAddedListener() {
        return new KafkaProgramManagerAddedListener(
            anApplicationConfig.programMngrDomainConfigurationApplicationService(),
            anApplicationConfig.programManagerCustomFieldApplicationServices(),
            exceptionHandlerService
        );
    }

    @Bean
    public KafkaCustomFieldChangedListener kafkaCustomFeildChangedListener(){
        return new KafkaCustomFieldChangedListener(anApplicationConfig.personApplicationServices(),
        exceptionHandlerService);
    }
}
