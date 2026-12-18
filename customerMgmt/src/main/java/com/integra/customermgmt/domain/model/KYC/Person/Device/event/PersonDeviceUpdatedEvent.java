package com.integra.customermgmt.domain.model.KYC.Person.Device.event;

import com.integra.common.domain.model.DomainEvent;
import com.integra.customermgmt.domain.model.KYC.Person.Device.entity.Device;
import lombok.ToString;
import java.util.Date;

@ToString
public class PersonDeviceUpdatedEvent implements DomainEvent {

    private int eventVersion;
    private Date occurredOn;
    private Device eventPayload;

    public PersonDeviceUpdatedEvent(Device eventPayload) {
        this.eventVersion = 1;
        this.occurredOn = new Date();
        this.eventPayload = eventPayload;
    }

    @Override
    public int eventVersion() {
        return this.eventVersion;
    }

    @Override
    public Date occurredOn() {
        return this.occurredOn;
    }

    public Device eventPayload() {
        return this.eventPayload;
    }
}
