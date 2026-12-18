package com.integra.common.notification;

import com.integra.common.application.ApplicationExceptionEvent;
import com.integra.common.domain.model.Command;
import com.integra.common.infrastrure.exception.ApplicationExceptionOccured;
import java.util.List;

public interface ApplicationExceptionNotificationPublisher {
    public void publish(
        ApplicationExceptionEvent aApplicationExceptionEvent,
        Command aCommand
    );

    public void publish(
        List<ApplicationExceptionEvent> aApplicationExceptionEventList,
        Command aCommand
    );

    public void publish(
        ApplicationExceptionOccured applicationExceptionOccured
    );
}
