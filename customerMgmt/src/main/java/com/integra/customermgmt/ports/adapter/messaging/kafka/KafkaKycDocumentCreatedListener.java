package com.integra.customermgmt.ports.adapter.messaging.kafka;

import com.integra.common.AssertionConcern;
import com.integra.common.infrastrure.exception.GlobalExceptionHandlerService;
import com.integra.common.notification.NotificationReader;
import com.integra.customermgmt.application.KYC.KYCApplicationServices;
import com.integra.customermgmt.application.KYC.commands.PerformNoKycCommand;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.DltStrategy;
import org.springframework.retry.annotation.Backoff;

public class KafkaKycDocumentCreatedListener extends AssertionConcern {

    private KYCApplicationServices kycApplicationServices;
    private GlobalExceptionHandlerService exceptionHandlerService;

    public KafkaKycDocumentCreatedListener(
        KYCApplicationServices kycApplicationServices,
        GlobalExceptionHandlerService exceptionHandlerService
    ) {
        this.kycApplicationServices = kycApplicationServices;
        this.exceptionHandlerService = exceptionHandlerService;
    }

    @RetryableTopic(attempts = "1", backoff = @Backoff(delay = 1000), dltStrategy = DltStrategy.ALWAYS_RETRY_ON_ERROR, autoCreateTopics = "true", retryTopicSuffix = "-retry", dltTopicSuffix = "-dlt")
    @KafkaListener(
        id = "customermgmt.KycDocumentCreated",
        topics = "com.integra.customermgmt.domain.model.KYC.KycDocumentCreated"
    )
    public void listenKycDocumentCreated(String aSerializedNotification) {
        try {
            NotificationReader notificationReader = new NotificationReader(
                aSerializedNotification
            );

            String personId = notificationReader.eventStringValue(
                "eventPayload.personID.id"
            );

            String programManagerId = notificationReader.eventStringValue(
                "eventPayload.programManagerId.id"
            );
            PerformNoKycCommand command = new PerformNoKycCommand(
                personId,
                programManagerId,
                "some additional data.."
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

            kycApplicationServices.performNoKYC(command);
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
