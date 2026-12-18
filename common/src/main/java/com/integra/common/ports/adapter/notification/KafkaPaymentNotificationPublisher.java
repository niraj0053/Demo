package com.integra.common.ports.adapter.notification;

import java.util.Map;
import java.util.UUID;

import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.kafka.core.KafkaTemplate;

import com.integra.common.domain.model.Command;
import com.integra.common.notification.NotificationSerializer;
import com.integra.common.notification.PaymentNotificationPublisher;

public class KafkaPaymentNotificationPublisher implements PaymentNotificationPublisher {

    private final KafkaTemplate<String, String> template;

    private final NotificationSerializer notificationSerializer;

    public KafkaPaymentNotificationPublisher(
            KafkaTemplate<String, String> template,
            NotificationSerializer notificationSerializer) {
        this.template = template;
        this.notificationSerializer = notificationSerializer;
    }

    @Override
    public void publish(String topic, Command command, Map<String, Object> headers) {

        String payload = notificationSerializer.serialize(command);

        ProducerRecord<String, String> record = new ProducerRecord<>(topic, UUID.randomUUID().toString(), payload);

        if (headers != null) {
            headers.forEach((k, v) -> record.headers().add(k, v.toString().getBytes()));
        }

        template.send(record);
    }

}
