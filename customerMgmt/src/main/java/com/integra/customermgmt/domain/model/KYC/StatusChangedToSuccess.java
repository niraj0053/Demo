package com.integra.customermgmt.domain.model.KYC;

import java.util.Date;

import com.integra.common.domain.model.DomainEvent;

import lombok.ToString;

/**
 * StatusChangedToSuccess
 */
@ToString
public class StatusChangedToSuccess implements DomainEvent {

  private int eventVersion;
  private KYCDocument eventPayload;
  private Date occurredOn;

  public StatusChangedToSuccess(KYCDocument aKycDocument) {
    super();

    this.eventVersion = 1;
    this.eventPayload = aKycDocument;
    this.occurredOn = new Date();
  }

  @Override
  public int eventVersion() {
    return this.eventVersion;
  }

  public KYCDocument eventPayload() {
    return this.eventPayload;
  }

  @Override
  public Date occurredOn() {
    return this.occurredOn;
  }

}
