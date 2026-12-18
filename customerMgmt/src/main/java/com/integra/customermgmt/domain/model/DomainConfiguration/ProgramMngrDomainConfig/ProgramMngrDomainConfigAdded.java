package com.integra.customermgmt.domain.model.DomainConfiguration.ProgramMngrDomainConfig;

import java.util.Date;

import com.integra.common.domain.model.DomainEvent;

import lombok.ToString;

@ToString
public class ProgramMngrDomainConfigAdded implements DomainEvent {

	private int eventVersion;
	private ProgramMngrDomainConfig eventPayload;
	private Date occurredOn;

	public ProgramMngrDomainConfigAdded(ProgramMngrDomainConfig programMngrDomainConfiguration) {
		super();
		this.eventVersion = 1;
		this.eventPayload = programMngrDomainConfiguration;
		this.occurredOn = new Date();
	}

	@Override
	public int eventVersion() {
		return this.eventVersion;
	}

	public ProgramMngrDomainConfig eventPayload() {
		return this.eventPayload;
	}

	@Override
	public Date occurredOn() {
		return this.occurredOn;
	}
}