package com.integra.common.notification;

public interface NotificationRepository {

	public void save(String notificationId, String typeName, String event);
	
	public String findById(final String notificationId);

	public void markPublished(final String notificationId);
}
