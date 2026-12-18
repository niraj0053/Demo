package com.integra.customermgmt.domain.model.Permission.personPermission;

import com.integra.common.domain.model.DomainEvent;
import java.util.Date;
import lombok.ToString;

@ToString
public class PersonRegistrationPermissionEnabled implements DomainEvent {

    private int eventVersion = 1;
    private PersonPermission eventPayload;
    private Date occurredOn;

    public PersonRegistrationPermissionEnabled(PersonPermission personPermission) {
        super();
        this.eventVersion = 1;
        this.occurredOn = new Date();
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
    public Date occurredOn() {
        return this.occurredOn;
    }
}
