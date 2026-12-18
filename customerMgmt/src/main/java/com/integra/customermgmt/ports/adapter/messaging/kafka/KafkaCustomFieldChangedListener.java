package com.integra.customermgmt.ports.adapter.messaging.kafka;

import com.integra.common.AssertionConcern;
import com.integra.common.infrastrure.exception.GlobalExceptionHandlerService;
import com.integra.common.notification.NotificationReader;
import com.integra.customermgmt.application.KYC.Person.PersonApplicationServices;
import com.integra.customermgmt.application.KYC.Person.commands.ChangeSearchKeyCommand;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.DltStrategy;
import org.springframework.retry.annotation.Backoff;

public class KafkaCustomFieldChangedListener extends AssertionConcern {

    private final PersonApplicationServices personApplicationServices;
    private final GlobalExceptionHandlerService globalExceptionHandlerService;

    public KafkaCustomFieldChangedListener(
        PersonApplicationServices personApplicationServices,
        GlobalExceptionHandlerService globalExceptionHandlerService
    ) {
        this.personApplicationServices = personApplicationServices;
        this.globalExceptionHandlerService = globalExceptionHandlerService;
    }

    @RetryableTopic(attempts = "1", backoff = @Backoff(delay = 1000), dltStrategy = DltStrategy.ALWAYS_RETRY_ON_ERROR, autoCreateTopics = "true", retryTopicSuffix = "-retry", dltTopicSuffix = "-dlt")
    @KafkaListener(
        id = "customermgmt.CustomFieldChanged",
        topics = "com.integra.customermgmt.domain.model.KYC.Person.CustomFieldChanged"
    )
    public void listenCustomFeild(String aSerializedNotification) {
        try {
            NotificationReader notificationReader = new NotificationReader(
                aSerializedNotification
            );

            ChangeSearchKeyCommand command = new ChangeSearchKeyCommand();

            command.setProgramManagerId(
                notificationReader.eventStringValue(
                    "eventPayload.programManagerId.id"
                )
            );
            command.setPersonId(
                notificationReader.eventStringValue("eventPayload.personID.id")
            );

            command.setCustomFieldId(
                notificationReader.eventStringValue(
                    "eventPayload.customFieldId"
                )
            );

            command.setUpdatedValue(
                notificationReader.eventStringValue(
                    "eventPayload.customFieldValue"
                )
            );

            command.correlationId = notificationReader.stringValue(
                "correlationId"
            );
            command.clientIpAddress = notificationReader.stringValue(
                "clientIpAddress"
            );
            command.latitude = notificationReader.stringValue("latitude");

            command.longitude = notificationReader.stringValue("longitude");

            command.clientId = notificationReader.stringValue("clientId");

            personApplicationServices.updateSearchKey(command);
        } catch (Exception e) {
            String methodName =
                this.getClass().getName() +
                "." +
                new Object() {}.getClass().getEnclosingMethod().getName();
            globalExceptionHandlerService.publishMQListenerExcpetion(
                e,
                aSerializedNotification,
                methodName
            );
            throw e;
        }
    }
}
