package com.integra.common.infrastrure.exception;

import java.util.Date;

import com.integra.common.application.ApplicationExceptionEvent;

import lombok.ToString;

@ToString
public class ApplicationExceptionOccured implements ApplicationExceptionEvent {

	private int eventVersion;
	private ApplicationException applicationException;
	private Date occuredOn;

	public ApplicationExceptionOccured(ApplicationException applicationException) {
		super();
		this.eventVersion = 1;
		this.applicationException = applicationException;
		this.occuredOn = new Date();
	}

	@Override
	public int eventVersion() {
		return this.eventVersion;
	}

	@Override
	public Date occurredOn() {
		return this.occuredOn;
	}

	public ApplicationException applicationException() {
		return this.applicationException;
	}

}
