package com.integra.customermgmt.ports.adapter.messaging.kafka;

import com.integra.common.AssertionConcern;
import com.integra.common.infrastrure.exception.GlobalExceptionHandlerService;
import com.integra.common.notification.NotificationReader;
import com.integra.customermgmt.application.DomainConfiguration.GroupDomainConfiguration.GroupDomainConfigurationApplicationService;
import com.integra.customermgmt.application.DomainConfiguration.GroupDomainConfiguration.commands.AddGroupDomainConfigurationCommand;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.DltStrategy;
import org.springframework.retry.annotation.Backoff;

public class KafkaGroupDomainConfigListener extends AssertionConcern {

    private GroupDomainConfigurationApplicationService applicationService;
    private GlobalExceptionHandlerService exceptionHandlerService;

    public KafkaGroupDomainConfigListener(
        GroupDomainConfigurationApplicationService applicationService,
        GlobalExceptionHandlerService exceptionHandlerService
    ) {
        this.applicationService = applicationService;
        this.exceptionHandlerService = exceptionHandlerService;
    }

    @RetryableTopic(attempts = "1", backoff = @Backoff(delay = 1000), dltStrategy = DltStrategy.ALWAYS_RETRY_ON_ERROR, autoCreateTopics = "true", retryTopicSuffix = "-retry", dltTopicSuffix = "-dlt")
    @KafkaListener(
        id = "customermgmt.GroupAdded",
        topics = "com.integra.customermgmt.domain.model.Group.GroupAdded"
    )
    public void listenGroupAdded(String aSerializedNotification) {
        try {
            NotificationReader notificationReader = new NotificationReader(
                aSerializedNotification
            );

            String programManagerId = notificationReader.eventStringValue(
                "eventPayload.programManagerId.id"
            );
            String groupId = notificationReader.eventStringValue(
                "eventPayload.groupId.id"
            );

            AddGroupDomainConfigurationCommand command =
                new AddGroupDomainConfigurationCommand(
                    programManagerId,
                    groupId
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
            applicationService.addGroupDomainConfiguration(command);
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
