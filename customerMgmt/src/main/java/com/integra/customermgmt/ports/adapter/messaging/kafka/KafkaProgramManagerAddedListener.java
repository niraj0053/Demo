package com.integra.customermgmt.ports.adapter.messaging.kafka;

import com.integra.common.AssertionConcern;
import com.integra.common.infrastrure.exception.GlobalExceptionHandlerService;
import com.integra.common.notification.NotificationReader;
import com.integra.customermgmt.application.DomainConfiguration.ProgramManagerDomainConfiguration.ProgramMngrDomainConfigurationApplicationService;
import com.integra.customermgmt.application.DomainConfiguration.ProgramManagerDomainConfiguration.commands.AddProgramMngrDomainConfigurationCommand;
import com.integra.customermgmt.application.KYC.CustomField.ProgramManager.ProgramManagerCustomFieldApplicationServices;
import com.integra.customermgmt.application.KYC.CustomField.ProgramManager.command.CreateProgramManagerCustomFieldCommand;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.DltStrategy;
import org.springframework.retry.annotation.Backoff;

public class KafkaProgramManagerAddedListener extends AssertionConcern {

    private ProgramMngrDomainConfigurationApplicationService programMngrDomainConfigurationApplicationService;
    private ProgramManagerCustomFieldApplicationServices programManagerCustomFieldApplicationServices;
    private GlobalExceptionHandlerService exceptionHandlerService;

    public KafkaProgramManagerAddedListener(
        ProgramMngrDomainConfigurationApplicationService programMngrDomainConfigurationApplicationService,
        ProgramManagerCustomFieldApplicationServices programManagerCustomFieldApplicationServices,
        GlobalExceptionHandlerService exceptionHandlerService
    ) {
        this.programMngrDomainConfigurationApplicationService =
            programMngrDomainConfigurationApplicationService;
        this.programManagerCustomFieldApplicationServices =
            programManagerCustomFieldApplicationServices;
        this.exceptionHandlerService = exceptionHandlerService;
    }

    @RetryableTopic(attempts = "1", backoff = @Backoff(delay = 1000), dltStrategy = DltStrategy.ALWAYS_RETRY_ON_ERROR, autoCreateTopics = "true", retryTopicSuffix = "-retry", dltTopicSuffix = "-dlt")
    @KafkaListener(
        id = "customermgmt.ProgramManagerAdded.ProgramMngrDomainConfiguration",
        topics = "com.integra.programMngrMgmt.domain.model.ProgramManager.ProgramManagerAdded"
    )
    public void programMngrDomainConfiguration(String aSerializedNotification) {
        try {
            NotificationReader notificationReader = new NotificationReader(
                aSerializedNotification
            );

            String programMngrId = notificationReader.eventStringValue(
                "eventPayload.programManagerId.id"
            );
            AddProgramMngrDomainConfigurationCommand command =
                new AddProgramMngrDomainConfigurationCommand(programMngrId);
            command.correlationId = notificationReader.stringValue(
                "correlationId"
            );
            command.clientIpAddress = notificationReader.stringValue(
                "clientIpAddress"
            );
            command.latitude = notificationReader.stringValue("latitude");
            command.longitude = notificationReader.stringValue("longitude");
            command.clientId = notificationReader.stringValue("clientId");
            programMngrDomainConfigurationApplicationService.addProgramMngrDomainConfiguration(
                command
            );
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

    @RetryableTopic(attempts = "1", backoff = @Backoff(delay = 1000), dltStrategy = DltStrategy.ALWAYS_RETRY_ON_ERROR, autoCreateTopics = "true", retryTopicSuffix = "-retry", dltTopicSuffix = "-dlt")
    @KafkaListener(
        id = "customermgmt.ProgramManagerAdded.CustomField",
        topics = "com.integra.programMngrMgmt.domain.model.ProgramManager.ProgramManagerAdded"
    )
    public void programMngrAddedListener(String aSerializedNotification) {
        try {
            NotificationReader notificationReader = new NotificationReader(
                aSerializedNotification
            );

            String programMngrId = notificationReader.eventStringValue(
                "eventPayload.programManagerId.id"
            );

            CreateProgramManagerCustomFieldCommand command =
                new CreateProgramManagerCustomFieldCommand();
            command.correlationId = notificationReader.stringValue(
                "correlationId"
            );
            command.programManagerId = programMngrId;
            command.clientIpAddress = notificationReader.stringValue(
                "clientIpAddress"
            );
            command.clientId = notificationReader.stringValue("clientId");
            command.latitude = notificationReader.stringValue("latitude");
            command.longitude = notificationReader.stringValue("longitude");

            programManagerCustomFieldApplicationServices.addCustomField(
                command
            );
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
