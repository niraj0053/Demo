package com.integra.customermgmt.domain.model.KYC.Person;

import com.integra.common.domain.model.DomainEvent;
import java.util.Date;

public class PersonGroupChanged implements DomainEvent {

    private int eventVersion;
    private java.util.Date occurredOn;
    private Person eventPayload;

    public PersonGroupChanged(Person aPerson) {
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
    public Date occurredOn() {
        return this.occurredOn;
    }

    public Person eventPayload() {
        return this.eventPayload;
    }
}
