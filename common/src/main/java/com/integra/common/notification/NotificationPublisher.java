package com.integra.common.notification;

import java.util.List;

import com.integra.common.domain.model.Command;
import com.integra.common.domain.model.DomainEvent;

public interface NotificationPublisher {

	public void publish(DomainEvent aDomainEvent, Command command);

	public void publish(List<DomainEvent> aDomainEventList, Command command);
}
