package com.integra.customermgmt.domain.model.Permission.groupPermission;

import com.integra.common.domain.model.DomainEvent;
import java.util.Date;
import lombok.ToString;

@ToString
public class GroupPersonRegistrationPermissionDisabled implements DomainEvent {

    private final int eventVersion = 1;
    private final GroupPermission eventPayload;
    private final Date occurredOn;

    public GroupPersonRegistrationPermissionDisabled(GroupPermission groupPermission) {
        this.eventPayload = groupPermission;
        this.occurredOn = new Date();
    }

    public GroupPermission eventPayload() {
        return eventPayload;
    }

    public int eventVersion() {
        return eventVersion;
    }

    public Date occurredOn() {
        return occurredOn;
    }
}
