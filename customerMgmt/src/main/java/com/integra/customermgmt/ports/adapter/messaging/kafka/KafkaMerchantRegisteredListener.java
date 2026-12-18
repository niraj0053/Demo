package com.integra.customermgmt.ports.adapter.messaging.kafka;

import com.integra.common.AssertionConcern;
import com.integra.common.infrastrure.exception.GlobalExceptionHandlerService;
import com.integra.common.notification.NotificationReader;
import com.integra.customermgmt.application.KYC.Merchant.MerchantApplicationServices;
import com.integra.customermgmt.application.KYC.Merchant.command.AddMerchantCommand;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.DltStrategy;
import org.springframework.retry.annotation.Backoff;

/**
 * KafkaMerchantRegisteredListener
 */
public class KafkaMerchantRegisteredListener extends AssertionConcern {

    private MerchantApplicationServices applicationServices;
    private GlobalExceptionHandlerService exceptionHandlerService;

    public KafkaMerchantRegisteredListener(
        MerchantApplicationServices applicationServices,
        GlobalExceptionHandlerService exceptionHandlerService
    ) {
        this.applicationServices = applicationServices;
        this.exceptionHandlerService = exceptionHandlerService;
    }

    @RetryableTopic(attempts = "1", backoff = @Backoff(delay = 1000), dltStrategy = DltStrategy.ALWAYS_RETRY_ON_ERROR, autoCreateTopics = "true", retryTopicSuffix = "-retry", dltTopicSuffix = "-dlt")
    @KafkaListener(
        id = "customermgmt.MerchantRegistered",
        topics = "com.integra.customermgmt.domain.model.KYC.Merchant.MerchantRegistered"
    )
    public void listen1(String aSerializedNotification) {
        try {
            NotificationReader notificationReader = new NotificationReader(
                aSerializedNotification
            );

            AddMerchantCommand command = new AddMerchantCommand(
                notificationReader.eventStringValue("merchant.merchantId.id")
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
