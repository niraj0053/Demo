package com.integra.programMngrMgmt.config.infrastructure.serializer;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.integra.common.notification.ApplicationExceptionNotificationSerializer;
import com.integra.common.notification.NotificationSerializer;
import com.integra.common.serializer.GSONSerializer;
import com.integra.common.serializer.JSONSerializer;

/**
 * Serializer
 */
@Configuration
public class SerializerConfig {

	@Bean
	public NotificationSerializer notificationSerializer() {
		return new NotificationSerializer(true);
	}

	@Bean
	public ApplicationExceptionNotificationSerializer exceptionNotificationSerializer() {
		return new ApplicationExceptionNotificationSerializer(true);
	}

	@Bean
	public JSONSerializer jsonSerializer() {
		return new GSONSerializer();
	}

}
