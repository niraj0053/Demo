package com.integra.customermgmt.domain.model.KYC.BankDetails.event;

import java.util.Date;
import com.integra.common.domain.model.DomainEvent;
import com.integra.customermgmt.domain.model.KYC.BankDetails.BankDetails;

import lombok.ToString;

@ToString
public class BankDetailsAddedEvent implements DomainEvent {
    private int eventVersion;
    private BankDetails eventPayload;
    private Date occurredOn;

    public BankDetailsAddedEvent(BankDetails bankDetails) {
        super();
        this.eventVersion = 1;
        this.eventPayload = bankDetails;
        this.occurredOn = new Date();
    }

    @Override
    public int eventVersion() {
        return this.eventVersion;
    }

    @Override
    public Date occurredOn() {
        return this.occurredOn;
    }

    public BankDetails eventPayload() {
        return this.eventPayload;
    }
}