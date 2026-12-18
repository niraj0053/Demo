package com.integra.customermgmt.domain.model.DomainConfiguration;

import java.util.Date;

import com.integra.common.domain.model.DomainEvent;

import lombok.ToString;

@ToString
public class DomainKycConfigurationChanged implements DomainEvent {

	private int eventVersion;
	private Date occurredOn;
	private DomainConfiguration eventPayload;

	public DomainKycConfigurationChanged(DomainConfiguration aDomainConfiguration) {
		super();
		this.eventVersion = 1;
		this.occurredOn = new Date();
		this.eventPayload = aDomainConfiguration;
	}

	@Override
	public int eventVersion() {
		return this.eventVersion;
	}

	@Override
	public Date occurredOn() {
		return this.occurredOn;
	}

	public DomainConfiguration eventPayload() {
		return this.eventPayload;
	}
}
