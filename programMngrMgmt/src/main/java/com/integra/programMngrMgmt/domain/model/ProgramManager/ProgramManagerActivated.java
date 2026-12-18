package com.integra.programMngrMgmt.domain.model.ProgramManager;

import java.util.Date;

import com.integra.common.domain.model.DomainEvent;

import lombok.ToString;

/**
 * ProgramManagerActivated
 */
@ToString
public class ProgramManagerActivated implements DomainEvent {

  private int eventVersion;
  private ProgramManager eventPayload;
  private Date occurredOn;

  public ProgramManagerActivated(ProgramManager aProgramManager) {
    super();

    this.eventVersion = 1;
    this.occurredOn = new Date();
    this.eventPayload = aProgramManager;
  }

  public ProgramManager eventPayload() {
    return this.eventPayload;
  }

  @Override
  public int eventVersion() {
    return this.eventVersion;
  }

  @Override
  public Date occurredOn() {
    return this.occurredOn;
  }

}
