package com.integra.customermgmt.domain.model.Permission.groupPermission;

import com.integra.common.domain.model.DomainEvent;
import lombok.ToString;

@ToString
public class GroupPersonRegistrationPermissionAdded implements DomainEvent {

    private int eventVersion = 1;
    private GroupPermission eventPayload;
    private java.util.Date occurredOn;

    public GroupPersonRegistrationPermissionAdded(GroupPermission groupPermission) {
        super();
        this.eventVersion = 1;
        this.occurredOn = new java.util.Date();
        this.eventPayload = groupPermission;
    }

    public GroupPermission eventPayload() {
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
