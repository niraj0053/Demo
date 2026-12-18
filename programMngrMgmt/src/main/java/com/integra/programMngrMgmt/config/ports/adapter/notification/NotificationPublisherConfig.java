package com.integra.programMngrMgmt.config.ports.adapter.notification;

import com.integra.common.infrastrure.notification.JDBCNotificationPublisher;
import com.integra.common.notification.ApplicationExceptionNotificationPublisher;
import com.integra.common.notification.NotificationPublisher;
import com.integra.common.ports.adapter.notification.KafkaNotificationPublisher;
import com.integra.common.ports.adapter.notification.kafkaExceptionNotificatioPublisher;
import com.integra.programMngrMgmt.config.infrastructure.persistence.PersistenceConfig;
import com.integra.programMngrMgmt.config.infrastructure.serializer.SerializerConfig;
import java.util.HashMap;
import java.util.Map;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.PropertySource;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;

/**
 * NotificationPublisherConfig
 */
@Configuration
@EnableKafka
@Import({ SerializerConfig.class })
@PropertySource("classpath:application.properties")
public class NotificationPublisherConfig {

    @Value("${kafka.bootstrap-server}")
    String bootstrapServer;

    @Value("${notification.publish.sink}")
    String notificationPublishSink;

    @Autowired
    PersistenceConfig persistenceConfig;

    @Autowired
    SerializerConfig aSerializerConfig;

    @Bean
    public NotificationPublisher notificationPublisher() {
        NotificationPublisher notificationPublisher = null;

        if (notificationPublishSink.equalsIgnoreCase("broker")) {
            notificationPublisher = new KafkaNotificationPublisher(
                kafkaTemplate(),
                aSerializerConfig.notificationSerializer()
            );
        } else if (notificationPublishSink.equalsIgnoreCase("db")) {
            notificationPublisher = new JDBCNotificationPublisher(
                persistenceConfig.notificationRepository(),
                aSerializerConfig.notificationSerializer()
            );
        } else {
            throw new IllegalArgumentException(
                String.format(
                    "invalid input '%s' is provided for notification publish sink. valid inputs [db/broker]",
                    notificationPublishSink
                )
            );
        }

        return notificationPublisher;
    }

    @Bean
    public ApplicationExceptionNotificationPublisher exceptionNotificationPublisher() {
        return new kafkaExceptionNotificatioPublisher(
            kafkaTemplate(),
            aSerializerConfig.exceptionNotificationSerializer()
        );
    }

    @Bean
    public ProducerFactory<String, String> producerFactory() {
        return new DefaultKafkaProducerFactory<>(senderProps());
    }

    private Map<String, Object> senderProps() {
        Map<String, Object> props = new HashMap<>();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServer);
        props.put(
            ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG,
            StringSerializer.class
        );
        props.put(
            ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG,
            StringSerializer.class
        );
        return props;
    }

    @Bean
    public KafkaTemplate<String, String> kafkaTemplate() {
        return new KafkaTemplate<String, String>(producerFactory());
    }
}
