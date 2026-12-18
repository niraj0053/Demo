package com.integra.customermgmt.domain.model.KYC.Person;

import com.integra.common.domain.model.DomainEvent;
import java.util.Date;
import lombok.ToString;

@ToString
public class PersonSuspended implements DomainEvent {

    private int eventVersion;
    private Person eventPayload;
    private Date occurredOn;

    public PersonSuspended(Person person) {
        super();
        this.eventVersion = 1;
        this.eventPayload = person;
        this.occurredOn = new Date();
    }

    @Override
    public int eventVersion() {
        return this.eventVersion;
    }

    public Person eventPayload() {
        return this.eventPayload;
    }

    @Override
    public Date occurredOn() {
        return this.occurredOn;
    }
}
