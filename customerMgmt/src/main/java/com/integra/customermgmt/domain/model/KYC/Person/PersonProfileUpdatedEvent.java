package com.integra.customermgmt.domain.model.KYC.Person;

import com.integra.common.domain.model.DomainEvent;

import lombok.ToString;

@ToString
public class PersonProfileUpdatedEvent implements DomainEvent {

    private int eventVersion;
    private java.util.Date occurredOn;
    private Person eventPayload;

    public PersonProfileUpdatedEvent(Person aPerson) {
        super();
        this.eventVersion = 1;
        this.occurredOn = new java.util.Date();
        this.eventPayload = aPerson;
    }

    @Override
    public int eventVersion() {
        return this.eventVersion;
    }

    @Override
    public java.util.Date occurredOn() {
        return this.occurredOn;
    }

    public Person eventPayload() {
        return this.eventPayload;
    }

}
