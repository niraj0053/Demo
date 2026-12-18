package com.integra.common.infrastrure.notification;

import com.integra.common.domain.model.Command;
import com.integra.common.domain.model.DomainEvent;
import com.integra.common.notification.Notification;
import com.integra.common.notification.NotificationPublisher;
import com.integra.common.notification.NotificationRepository;
import com.integra.common.notification.NotificationSerializer;
import java.util.List;
import java.util.UUID;

public class JDBCNotificationPublisher implements NotificationPublisher {

    private final NotificationRepository notificationRepository;
    private final NotificationSerializer notificationSerializer;

    public JDBCNotificationPublisher(
        NotificationRepository notificationRepository,
        NotificationSerializer notificationSerializer
    ) {
        super();
        this.notificationRepository = notificationRepository;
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
        notificationRepository.save(
            aNotification.notificationId(),
            aNotification.typeName(),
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
