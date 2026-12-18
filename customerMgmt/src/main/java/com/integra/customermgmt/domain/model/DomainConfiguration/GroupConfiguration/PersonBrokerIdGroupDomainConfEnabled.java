package com.integra.customermgmt.domain.model.DomainConfiguration.GroupConfiguration;

import com.integra.common.domain.model.DomainEvent;
import java.util.Date;
import lombok.ToString;

@ToString
public class PersonBrokerIdGroupDomainConfEnabled implements DomainEvent {

    private int eventVersion;
    private Date occurredOn;
    private GroupDomainConfiguration eventPayload;

    public PersonBrokerIdGroupDomainConfEnabled(
        GroupDomainConfiguration aGroupDomainConfiguration
    ) {
        super();
        this.eventVersion = 1;
        this.occurredOn = new Date();
        this.eventPayload = aGroupDomainConfiguration;
    }

    @Override
    public int eventVersion() {
        return this.eventVersion;
    }

    @Override
    public Date occurredOn() {
        return this.occurredOn;
    }

    public GroupDomainConfiguration eventPayload() {
        return this.eventPayload;
    }
}
