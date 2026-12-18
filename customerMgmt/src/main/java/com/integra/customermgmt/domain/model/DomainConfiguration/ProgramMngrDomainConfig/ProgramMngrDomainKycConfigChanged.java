package com.integra.customermgmt.domain.model.DomainConfiguration.ProgramMngrDomainConfig;

import java.util.Date;

import com.integra.common.domain.model.DomainEvent;

import lombok.ToString;

@ToString
public class ProgramMngrDomainKycConfigChanged implements DomainEvent {

	private int eventVersion;
	private Date occurredOn;
	private ProgramMngrDomainConfig eventPayload;

	public ProgramMngrDomainKycConfigChanged(ProgramMngrDomainConfig aProgramMngrDomainConfiguration) {
		super();
		this.eventVersion = 1;
		this.occurredOn = new Date();
		this.eventPayload = aProgramMngrDomainConfiguration;
	}

	@Override
	public int eventVersion() {
		return this.eventVersion;
	}

	@Override
	public Date occurredOn() {
		return this.occurredOn;
	}

	public ProgramMngrDomainConfig eventPayload() {
		return this.eventPayload;
	}

}