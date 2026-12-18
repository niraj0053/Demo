package com.integra.customermgmt.domain.model.DomainConfiguration.GroupConfiguration;

import java.util.Date;

import com.integra.common.domain.model.DomainEvent;

import lombok.ToString;

@ToString
public class GroupDomainKycConfigChanged implements DomainEvent {

	private int eventVersion;
	private Date occurredOn;
	private GroupDomainConfiguration eventPayload;

	public GroupDomainKycConfigChanged(GroupDomainConfiguration aGroupDomainConfiguration) {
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
