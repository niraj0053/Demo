package com.integra.common.ports.adapter.notification;

import com.integra.common.application.ApplicationExceptionEvent;
import com.integra.common.domain.model.Command;
import com.integra.common.infrastrure.exception.ApplicationExceptionOccured;
import com.integra.common.notification.ApplicationExceptionNotification;
import com.integra.common.notification.ApplicationExceptionNotificationPublisher;
import com.integra.common.notification.ApplicationExceptionNotificationSerializer;
import java.util.List;
import java.util.UUID;
import org.springframework.kafka.core.KafkaTemplate;

public class kafkaExceptionNotificatioPublisher
    implements ApplicationExceptionNotificationPublisher {

    private final KafkaTemplate<String, String> template;
    private final ApplicationExceptionNotificationSerializer exceptionNotificationSerializer;

    public kafkaExceptionNotificatioPublisher(
        KafkaTemplate<String, String> template,
        ApplicationExceptionNotificationSerializer exceptionNotificationSerializer
    ) {
        this.template = template;
        this.exceptionNotificationSerializer = exceptionNotificationSerializer;
    }

    @Override
    public void publish(
        ApplicationExceptionEvent aApplicationExceptionEvent,
        Command aCommand
    ) {
        ApplicationExceptionNotification aExceptionNotification =
            new ApplicationExceptionNotification(
                aCommand.clientId,
                aCommand.clientRequestId,
                aCommand.correlationId,
                aCommand.transactionId,
                aCommand.clientIpAddress,
                aCommand.latitude,
                aCommand.longitude,
                UUID.randomUUID().toString(),
                aApplicationExceptionEvent
            );
        String aSerializedExceptionNotification =
            exceptionNotificationSerializer.serialize(aExceptionNotification);
        template.send(
            aExceptionNotification.typeName(),
            UUID.randomUUID().toString(),
            aSerializedExceptionNotification
        );
    }

    @Override
    public void publish(
        List<ApplicationExceptionEvent> aApplicationExceptionEventList,
        Command aCommand
    ) {
        for (ApplicationExceptionEvent aApplicationExceptionEvent : aApplicationExceptionEventList) {
            this.publish(aApplicationExceptionEvent, aCommand);
        }
    }

    @Override
    public void publish(
        ApplicationExceptionOccured applicationExceptionOccured
    ) {
        ApplicationExceptionNotification aExceptionNotification =
            new ApplicationExceptionNotification(
                applicationExceptionOccured.applicationException().clientId(),
                applicationExceptionOccured.applicationException().clientRequestId(),
                applicationExceptionOccured
                    .applicationException()
                    .correlationId(),
                applicationExceptionOccured
                    .applicationException()
                    .transactionId(),
                applicationExceptionOccured
                    .applicationException()
                    .clientIpAddress(),
                applicationExceptionOccured.applicationException().latitude(),
                applicationExceptionOccured.applicationException().longitude(),
                UUID.randomUUID().toString(),
                applicationExceptionOccured
            );
        String aSerializedExceptionNotification =
            exceptionNotificationSerializer.serialize(aExceptionNotification);
        template.send(
            aExceptionNotification.typeName(),
            UUID.randomUUID().toString(),
            aSerializedExceptionNotification
        );
    }
}
