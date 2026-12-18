package com.integra.customermgmt.domain.model.KYC.CustomFields.ProgramManager;

import com.integra.common.domain.model.DomainEvent;
import java.util.Date;
import lombok.ToString;

/**
 * ProgramManagerCustomFieldCreated
 */
@ToString
public class ProgramManagerCustomFieldCreated implements DomainEvent {

    private int eventVersion;
    private ProgramManagerCustomField eventPayload;
    private Date occurredOn;

    public ProgramManagerCustomFieldCreated(
        ProgramManagerCustomField eventPayload
    ) {
        super();
        this.setEventVersion(1);
        this.setEventPayload(eventPayload);
        this.setOccurredOn(new Date());
    }

    @Override
    public int eventVersion() {
        return this.eventVersion;
    }

    @Override
    public Date occurredOn() {
        return this.occurredOn;
    }

    public int getEventVersion() {
        return eventVersion;
    }

    private void setEventVersion(int eventVersion) {
        this.eventVersion = eventVersion;
    }

    public ProgramManagerCustomField getEventPayload() {
        return eventPayload;
    }

    private void setEventPayload(ProgramManagerCustomField eventPayload) {
        this.eventPayload = eventPayload;
    }

    public Date getOccurredOn() {
        return occurredOn;
    }

    private void setOccurredOn(Date occurredOn) {
        this.occurredOn = occurredOn;
    }
}
