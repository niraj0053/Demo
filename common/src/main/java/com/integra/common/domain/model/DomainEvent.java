package com.integra.common.domain.model;

import java.util.Date;

/**
 * DomainEvent
 */
public interface DomainEvent {

  public int eventVersion();

  public Date occurredOn();

}
