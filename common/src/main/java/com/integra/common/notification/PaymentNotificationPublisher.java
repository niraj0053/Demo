package com.integra.common.notification;

import java.util.Map;

import com.integra.common.domain.model.Command;

public interface PaymentNotificationPublisher {

    	public void publish(String topic , Command command, Map<String, Object> headers);
}