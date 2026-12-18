package com.integra.common.application;

import java.util.List;

public interface ApplicationExceptionEventPublisher {

	public void publish(ApplicationExceptionEvent aExceptionEvent);

	public void publish(List<ApplicationExceptionEvent> aExceptionEventList);

}
