package com.integra.common.domain.model;

import java.util.List;

/**
 * DomainEventPublisher
 */
public interface DomainEventPublisher {

  public void publish(DomainEvent aDomainEvent);

  public void publish(List<DomainEvent> aDomainEventList);

}
