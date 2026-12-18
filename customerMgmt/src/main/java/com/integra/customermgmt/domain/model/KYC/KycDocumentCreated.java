package com.integra.customermgmt.domain.model.KYC;

import java.util.Date;

import com.integra.common.domain.model.DomainEvent;

import lombok.ToString;

@ToString
public class KycDocumentCreated implements DomainEvent {

	private int eventVersion;
	private Date occurredOn;
	private KYCDocument eventPayload;

	public KycDocumentCreated(KYCDocument aKycDocument) {
		super();
		this.eventVersion = 1;
		this.occurredOn = new Date();
		this.eventPayload = aKycDocument;
	}

	@Override
	public int eventVersion() {
		return this.eventVersion;
	}

	@Override
	public Date occurredOn() {
		return this.occurredOn;
	}

	public KYCDocument eventPayload() {
		return this.eventPayload;
	}
}
