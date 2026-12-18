package com.integra.customermgmt.domain.model.KYC.Person;

import java.util.Date;

import com.integra.common.domain.model.DomainEvent;

import lombok.ToString;

/**
 * PersonContactInformationChanged
 */
@ToString
public class PersonContactInformationChanged implements DomainEvent {

  private int eventVersion;
  private Date occurredOn;
  private Person eventPayload;

  public PersonContactInformationChanged(Person aPerson) {
    super();
    this.eventVersion = 1;
    this.occurredOn = new Date();
    this.eventPayload = aPerson;
  }

  @Override
  public int eventVersion() {
    return this.eventVersion;
  }

  @Override
  public Date occurredOn() {
    return this.occurredOn;
  }

  public Person eventPayload() {
    return this.eventPayload;
  }

}
