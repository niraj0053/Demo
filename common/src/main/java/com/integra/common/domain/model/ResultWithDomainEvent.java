package com.integra.common.domain.model;

/**
 * ResultWithDomainEvents
 */
public class ResultWithDomainEvent<A, E extends DomainEvent> {

	public final A result;

	public final E event;

	public ResultWithDomainEvent(A result, E event) {
		this.result = result;
		this.event = event;
	}

}
