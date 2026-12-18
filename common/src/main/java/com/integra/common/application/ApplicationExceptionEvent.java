package com.integra.common.application;

import java.util.Date;

public interface ApplicationExceptionEvent {

	public int eventVersion();

	public Date occurredOn();

}
