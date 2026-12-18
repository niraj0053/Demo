package com.integra.common.application;

public class ReslutWithApplicationExceptionEvent<A, E extends ApplicationExceptionEvent> {

	public final A result;
	public final E event;

	public ReslutWithApplicationExceptionEvent(A result, E event) {
		this.result = result;
		this.event = event;
	}

}
