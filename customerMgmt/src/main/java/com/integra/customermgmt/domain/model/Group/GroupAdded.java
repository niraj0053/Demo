package com.integra.customermgmt.domain.model.Group;

import java.util.Date;

import com.integra.common.domain.model.DomainEvent;

import lombok.ToString;

@ToString
public class GroupAdded implements DomainEvent {

	private int eventVersion;
	private Group eventPayload;
	private Date occurredOn;

	public GroupAdded(Group group) {
		super();
		this.eventVersion = 1;
		this.eventPayload = group;
		this.occurredOn = new Date();
	}

	@Override
	public int eventVersion() {
		return this.eventVersion;
	}

	public Group eventPayload() {
		return this.eventPayload;
	}

	@Override
	public Date occurredOn() {
		return this.occurredOn;
	}
}
