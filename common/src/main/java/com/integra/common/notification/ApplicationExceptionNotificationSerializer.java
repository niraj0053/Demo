package com.integra.common.notification;

import com.integra.common.serializer.AbstractSerializer;

public class ApplicationExceptionNotificationSerializer extends AbstractSerializer {

	public ApplicationExceptionNotificationSerializer(boolean isCompact) {
		this(false, isCompact);
	}

	public ApplicationExceptionNotificationSerializer(boolean isPretty, boolean isCompact) {
		super(isPretty, isCompact);
	}

	public String serialize(ApplicationExceptionNotification aExceptionNotification) {
		String serialization = this.gson().toJson(aExceptionNotification);

		return serialization;
	}

	public <T extends ApplicationExceptionNotification> T deserialize(String aSerialization, final Class<T> aType) {
		T notification = this.gson().fromJson(aSerialization, aType);

		return notification;
	}

}
