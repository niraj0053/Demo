package com.integra.customermgmt.ports.adapter.messaging.kafka;

import com.integra.common.AssertionConcern;
import com.integra.common.infrastrure.exception.GlobalExceptionHandlerService;
import com.integra.common.notification.NotificationReader;
import com.integra.customermgmt.application.KYC.KYCApplicationServices;
import com.integra.customermgmt.application.KYC.commands.CreateKYCDocumentCommand;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.DltStrategy;
import org.springframework.retry.annotation.Backoff;

/**
 * KafkaPersonRegisteredListener
 */
public class KafkaPersonRegisteredListener extends AssertionConcern {

    private KYCApplicationServices applicationServices;
    private GlobalExceptionHandlerService exceptionHandlerService;

    public KafkaPersonRegisteredListener(
        KYCApplicationServices applicationServices,
        GlobalExceptionHandlerService exceptionHandlerService
    ) {
        this.applicationServices = applicationServices;
        this.exceptionHandlerService = exceptionHandlerService;
    }

    @RetryableTopic(attempts = "1", backoff = @Backoff(delay = 1000), dltStrategy = DltStrategy.ALWAYS_RETRY_ON_ERROR, autoCreateTopics = "true", retryTopicSuffix = "-retry", dltTopicSuffix = "-dlt")
    @KafkaListener(
        id = "customermgmt.PersonRegistered",
        topics = "com.integra.customermgmt.domain.model.KYC.Person.PersonRegistered"
    )
    public void listen1(String aSerializedNotification) {
        try {
            NotificationReader notificationReader = new NotificationReader(
                aSerializedNotification
            );
            CreateKYCDocumentCommand command = new CreateKYCDocumentCommand();
            command.setPersonId(
                notificationReader.eventStringValue("eventPayload.personID.id")
            );
            command.setProgramManagerId(
                notificationReader.eventStringValue(
                    "eventPayload.programManagerId.id"
                )
            );
            command.setGroupId(
                notificationReader.eventStringValue("eventPayload.groupId.id")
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

            applicationServices.createKycDocument(command);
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
