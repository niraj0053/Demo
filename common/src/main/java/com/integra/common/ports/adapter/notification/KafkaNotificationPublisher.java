package com.integra.common.ports.adapter.notification;

import com.integra.common.domain.model.Command;
import com.integra.common.domain.model.DomainEvent;
import com.integra.common.notification.Notification;
import com.integra.common.notification.NotificationPublisher;
import com.integra.common.notification.NotificationSerializer;
import java.util.List;
import java.util.UUID;
import org.springframework.kafka.core.KafkaTemplate;

/**
 * KafkaEventPublisher
 */
public class KafkaNotificationPublisher implements NotificationPublisher {

    private final KafkaTemplate<String, String> template;

    private final NotificationSerializer notificationSerializer;

    public KafkaNotificationPublisher(
        KafkaTemplate<String, String> template,
        NotificationSerializer notificationSerializer
    ) {
        this.template = template;
        this.notificationSerializer = notificationSerializer;
    }

    @Override
    public void publish(DomainEvent aDomainEvent, Command command) {
        Notification aNotification = new Notification(
            command.clientId,
            command.clientRequestId,
            command.correlationId,
            command.transactionId,
            command.clientIpAddress,
            command.latitude,
            command.longitude,
            UUID.randomUUID().toString(),
            aDomainEvent
        );
        String aSerializedNotification = notificationSerializer.serialize(
            aNotification
        );
        template.send(
            aNotification.typeName(),
            UUID.randomUUID().toString(),
            aSerializedNotification
        );
    }

    @Override
    public void publish(List<DomainEvent> aDomainEventList, Command command) {
        for (DomainEvent aDomainEvent : aDomainEventList) {
            this.publish(aDomainEvent, command);
        }
    }
}
