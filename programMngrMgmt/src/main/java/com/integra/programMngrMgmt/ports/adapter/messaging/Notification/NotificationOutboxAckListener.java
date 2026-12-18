package com.integra.programMngrMgmt.ports.adapter.messaging.Notification;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.integra.common.infrastrure.exception.GlobalExceptionHandlerService;
import com.integra.common.notification.NotificationReader;
import com.integra.common.notification.NotificationRepository;

/**
 * Closes the two-state outbox loop: the Debezium EventRouter CDC picks up every row inserted
 * into "notificationRepository" (published = false) and routes it to a Kafka topic named after
 * the domain event's class (event_type). This listener subscribes to all of those topics,
 * reads the notificationId out of the delivered payload, fetches the stored notification by
 * that id, and flips published back to true once delivery is confirmed.
 */
@Component
public class NotificationOutboxAckListener {

	private final NotificationRepository notificationRepository;
	private final GlobalExceptionHandlerService exceptionHandlerService;

	public NotificationOutboxAckListener(
			final NotificationRepository notificationRepository,
			final GlobalExceptionHandlerService exceptionHandlerService) {
		this.notificationRepository = notificationRepository;
		this.exceptionHandlerService = exceptionHandlerService;
	}

	@KafkaListener(
			topicPattern = "com\\.integra\\.programMngrMgmt\\.domain\\.model\\..*",
			groupId = "program-mngr-mgmt-notification-outbox-ack-group")
	public void onNotificationPublished(final ConsumerRecord<String, String> record) {
		try {
			final String notificationId = new NotificationReader(record.value()).notificationIdAsString();
			final String notificationDetails = notificationRepository.findById(notificationId);
			if (notificationDetails == null) {
				throw new IllegalStateException("No notification found for id " + notificationId);
			}
			notificationRepository.markPublished(notificationId);
		} catch (final Exception e) {
			handleException(e, record.value());
			throw e;
		}
	}

	private void handleException(final Exception e, final String eventData) {
		final String methodName = this.getClass().getName() + "." +
				new Object() {}.getClass().getEnclosingMethod().getName();
		exceptionHandlerService.publishMQListenerExcpetion(e, eventData, methodName);
	}
}
