package com.integra.customermgmt.ports.adapter.messaging.kafka;

import com.integra.common.AssertionConcern;
import com.integra.common.infrastrure.exception.GlobalExceptionHandlerService;
import com.integra.common.notification.NotificationReader;
import com.integra.customermgmt.application.KYC.Person.PersonApplicationServices;
import com.integra.customermgmt.application.KYC.Person.commands.AddPersonCommand;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.DltStrategy;
import org.springframework.retry.annotation.Backoff;

/**
 * KafkaStatusChangedToSuccessListener
 */
public class KafkaStatusChangedToSuccessListener extends AssertionConcern {

    private PersonApplicationServices applicationServices;
    private GlobalExceptionHandlerService exceptionHandlerService;

    public KafkaStatusChangedToSuccessListener(
        PersonApplicationServices applicationServices,
        GlobalExceptionHandlerService exceptionHandlerService
    ) {
        this.applicationServices = applicationServices;
        this.exceptionHandlerService = exceptionHandlerService;
    }

    @RetryableTopic(attempts = "1", backoff = @Backoff(delay = 1000), dltStrategy = DltStrategy.ALWAYS_RETRY_ON_ERROR, autoCreateTopics = "true", retryTopicSuffix = "-retry", dltTopicSuffix = "-dlt")
    @KafkaListener(
        id = "customermgmt.StatusChangedToSuccess",
        topics = "com.integra.customermgmt.domain.model.KYC.StatusChangedToSuccess"
    )
    public void listen2(String aSerializedNotification) {
        try {
            NotificationReader notificationReader = new NotificationReader(
                aSerializedNotification
            );
            AddPersonCommand command = new AddPersonCommand(
                notificationReader.eventStringValue("eventPayload.personID.id"),
                notificationReader.eventStringValue(
                    "eventPayload.programManagerId.id"
                )
            );
            command.correlationId = notificationReader.stringValue(
                "correlationId"
            );
            command.clientIpAddress = notificationReader.stringValue(
                "clientIpAddress"
            );
            command.clientId = notificationReader.stringValue("clientId");
            command.latitude = notificationReader.stringValue("latitude");
            command.longitude = notificationReader.stringValue("longitude");

            applicationServices.add(command);
        } catch (Exception e) {
            String methodName =
                this.getClass().getName() +
                "." +
                new Object() {}.getClass().getEnclosingMethod().getName();
            exceptionHandlerService.publishMQListenerExcpetion(
                e,
                aSerializedNotification,
                methodName
            );
            throw e;
        }
    }
}
