package com.integra.customermgmt.domain.model.Permission.personPermission;

import com.integra.common.domain.model.DomainEvent;
import lombok.ToString;

@ToString
public class PersonRegistrationPermissionDisabled implements DomainEvent {

    private int eventVersion = 1;
    private PersonPermission eventPayload;
    private java.util.Date occurredOn;

    public PersonRegistrationPermissionDisabled(PersonPermission personPermission) {
        super();
        this.eventVersion = 1;
        this.occurredOn = new java.util.Date();
        this.eventPayload = personPermission;
    }

    public PersonPermission eventPayload() {
        return this.eventPayload;
    }

    @Override
    public int eventVersion() {
        return this.eventVersion;
    }

    @Override
    public java.util.Date occurredOn() {
        return this.occurredOn;
    }
}
