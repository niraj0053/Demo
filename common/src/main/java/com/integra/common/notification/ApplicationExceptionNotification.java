package com.integra.common.notification;

import com.integra.common.AssertionConcern;
import com.integra.common.application.ApplicationExceptionEvent;
import java.io.Serializable;
import java.util.Date;

public class ApplicationExceptionNotification
    extends AssertionConcern
    implements Serializable {

    private static final long serialVersionUID = 1L;

    private ApplicationExceptionEvent event;
    private String correlationId;
    private String transactionId;
    private String clientIpAddress;
    private String latitude;
    private String longitude;
    private String notificationId;
    private Date occurredOn;
    private String typeName;
    private int version;
    private String clientId;
    private String clientRequestId;

    public ApplicationExceptionNotification(
        String clientId,
        String clientRequestId,
        String correlationId,
        String transactionId,
        String clientIpAddress,
        String latitude,
        String longitude,
        String aNotificationId,
        ApplicationExceptionEvent anEvent
    ) {
        this();
        this.setClientId(clientId);
        this.setClientRequestId(clientRequestId);
        this.setEvent(anEvent);
        this.setCorrelationId(correlationId);
        this.setTransactionId(transactionId);
        this.setClientIpAddress(clientIpAddress);
        this.setLatitude(latitude);
        this.setLongitude(longitude);
        this.setNotificationId(aNotificationId);
        this.setOccurredOn(anEvent.occurredOn());
        this.setTypeName(anEvent.getClass().getName());
        this.setVersion(anEvent.eventVersion());
    }

    @SuppressWarnings("unchecked")
    public <T extends ApplicationExceptionEvent> T event() {
        return (T) this.event;
    }

    public String correlationId() {
        return this.correlationId;
    }

    public String transactionId() {
        return this.transactionId;
    }

    public String clientIpAddress() {
        return this.clientIpAddress;
    }

    public String latitude() {
        return this.latitude;
    }

    public String longitude() {
        return this.longitude;
    }

    public String notificationId() {
        return this.notificationId;
    }

    public Date occurredOn() {
        return this.occurredOn;
    }

    public String typeName() {
        return this.typeName;
    }

    public int version() {
        return version;
    }
    public String clientId() {
        return this.clientId;
    }
    public String clientRequestId() {
        return this.clientRequestId;
    }

    @Override
    public boolean equals(Object anObject) {
        boolean equalObjects = false;

        if (anObject != null && this.getClass() == anObject.getClass()) {
            Notification typedObject = (Notification) anObject;
            equalObjects = this.notificationId() ==
            typedObject.notificationId();
        }

        return equalObjects;
    }

    @Override
    public int hashCode() {
        int hashCodeValue = +(3017 * 197) + this.notificationId().hashCode();

        return hashCodeValue;
    }

    @Override
    public String toString() {
        return (
            "Notification [event=" +
            event +
            ", " +
            "correlationId=" +
            correlationId +
            ",clientId=" + clientId +
            ",clientRequestId=" + clientRequestId +
            ", transactionId=" +
            transactionId +
            ", clientIpAddress=" +
            clientIpAddress +
            ", latitude=" +
            latitude +
            ", longitude=" +
            longitude +
            ", notificationId=" +
            notificationId +
            ", occurredOn=" +
            occurredOn +
            ", typeName=" +
            typeName +
            ", version=" +
            version +
            "]"
        );
    }

    protected ApplicationExceptionNotification() {
        super();
    }

    protected void setEvent(ApplicationExceptionEvent anEvent) {
        this.assertArgumentNotNull(anEvent, "The event is required.");

        this.event = anEvent;
    }

    protected void setCorrelationId(String aCorrelationId) {
        this.correlationId = aCorrelationId;
    }

    protected void setTransactionId(String aTransactionId) {
        this.transactionId = aTransactionId;
    }

    protected void setClientIpAddress(String anClientIpAddress) {
        this.clientIpAddress = anClientIpAddress;
    }

    protected void setClientId(String aClientId) {
        this.clientId = aClientId;
    }

    protected void setClientRequestId(String aClientRequestId) {
        this.clientRequestId = aClientRequestId;
    }

    protected void setLatitude(String aLatitude) {
        this.latitude = aLatitude;
    }

    protected void setLongitude(String aLongitude) {
        this.longitude = aLongitude;
    }

    protected void setNotificationId(String aNotificationId) {
        this.notificationId = aNotificationId;
    }

    protected void setOccurredOn(Date anOccurredOn) {
        this.occurredOn = anOccurredOn;
    }

    protected void setTypeName(String aTypeName) {
        this.assertArgumentNotEmpty(aTypeName, "The type name is required.");
        this.assertArgumentLength(
                aTypeName,
                200,
                "The type name must be 200 characters or less."
            );

        this.typeName = aTypeName;
    }

    private void setVersion(int aVersion) {
        this.version = aVersion;
    }
}
