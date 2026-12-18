package com.integra.customermgmt.integration.support;

import java.time.Duration;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;

import com.integra.customermgmt.integration.support.IntegrationTestFixtures.OutboxEvent;

/**
 * Stands in for the Debezium outbox relay (infrastructure/cdc, EventRouter): sends an outbox row's
 * {@code event} column, unchanged, to the topic named by its {@code event_type}. Also reads the
 * listener's dead-letter topic to prove a record was processed and rejected.
 */
public final class OutboxKafkaRelay {

    /** Dead-letter topic of KafkaCustomFieldChangedListener (dltTopicSuffix "-dlt"). */
    public static final String CUSTOM_FIELD_CHANGED_DLT = AbstractIntegrationTest.CUSTOM_FIELD_CHANGED_TOPIC + "-dlt";

    private OutboxKafkaRelay() {
    }

    /** Relays one outbox row to Kafka exactly as the CDC EventRouter would. */
    public static void relay(OutboxEvent event) {
        try (KafkaProducer<String, String> producer = new KafkaProducer<>(Map.of(
                ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, AbstractIntegrationTest.KAFKA.getBootstrapServers(),
                ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class,
                ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class))) {
            producer.send(new ProducerRecord<>(event.eventType(), event.eventId(), event.raw())).get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("interrupted while relaying the outbox row", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("could not relay the outbox row", e);
        }
    }

    /** Reads the dead-letter topic until a record carrying {@code notificationId} arrives, or the timeout passes. */
    public static Optional<String> awaitDeadLetter(String notificationId, Duration timeout) {
        try (KafkaConsumer<String, String> consumer = new KafkaConsumer<>(Map.of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, AbstractIntegrationTest.KAFKA.getBootstrapServers(),
                ConsumerConfig.GROUP_ID_CONFIG, "it-dlt-" + UUID.randomUUID(),
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest",
                ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class,
                ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class))) {
            consumer.subscribe(java.util.List.of(CUSTOM_FIELD_CHANGED_DLT));
            long deadline = System.nanoTime() + timeout.toNanos();
            while (System.nanoTime() < deadline) {
                for (ConsumerRecord<String, String> record : consumer.poll(Duration.ofMillis(500))) {
                    if (record.value() != null && record.value().contains(notificationId)) {
                        return Optional.of(record.value());
                    }
                }
            }
            return Optional.empty();
        }
    }
}
