package com.integra.common.notification;

import org.junit.jupiter.api.Test;

public class NotificationReaderTest {

    @Test
    public void readerTest() {
        String aSerializedNotification =
            "{\"event\":{\"eventVersion\":1,\"kycDocument\":{\"programManagerId\":{\"id\":\"integra-0001\"},\"personID\":{\"id\":\"918867739707\"},\"kycid\":{\"id\":\"0a78cb5a-121c-4178-a97d-580269af7521\"}},\"occurredOn\":\"1671778769095\"},\"notificationId\":\"60210b56-dfea-4d50-95b7-9ad7428219c7\",\"occurredOn\":\"1671778769095\",\"typeName\":\"com.integra.customermgmt.domain.model.KYC.StatusChangedToSuccess\",\"version\":1}";
        NotificationReader notificationReader = new NotificationReader(
            aSerializedNotification
        );
    }
}
