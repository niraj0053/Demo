package com.integra.common.notification;

import com.integra.common.AssertionConcern;
import com.integra.common.domain.model.DomainEvent;
import java.io.Serializable;
import java.util.Date;

public class Notification extends AssertionConcern implements Serializable {

    private static final long serialVersionUID = 1L;

    private DomainEvent event;
    private String correlationId;
    private String transactionId;
    private String notificationId;
    private String clientIpAddress;
    private String latitude;
    private String longitude;
    private Date occurredOn;
    private String typeName;
    private int version;
    private String clientId;
    private String clientRequestId;
    private String topic;

    public Notification(
            String clientId,
            String clientRequestId,
            String correlationId,
            String transactionId,
            String clientIpAddress,
            String latitude,
            String longitude,
            String aNotificationId,
            DomainEvent anEvent) {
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
    public <T extends DomainEvent> T event() {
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

    public String clientRequestId() {
        return this.clientRequestId;
    }

    public String topic() {
        return this.topic;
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

    @Override
    public boolean equals(Object anObject) {
        boolean equalObjects = false;

        if (anObject != null && this.getClass() == anObject.getClass()) {
            Notification typedObject = (Notification) anObject;
            equalObjects = this.notificationId() == typedObject.notificationId();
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
        return ("Notification [event=" +
                event +
                ", clientId=" +
                clientId +
                ",clientRequestId=" + clientRequestId +
                ", correlationId=" +
                correlationId +
                ", transactionId=" +
                transactionId +
                ",notificationId=" +
                notificationId +
                ", clientIpAddress=" +
                clientIpAddress +
                ", latitude=" +
                latitude +
                ", longitude=" +
                longitude +
                ", occurredOn=" +
                occurredOn +
                ", typeName=" +
                typeName +
                ", version=" +
                version +
                "]");
    }

    protected Notification() {
        super();
    }

    public Notification(
            String clientId2,
            String clientRequestId2,
            String correlationId2,
            String transactionId2,
            String clientIpAddress2,
            String latitude2,
            String longitude2,
            String string,
            String topic) {

        this();
        this.setClientId(clientId2);
        this.setClientRequestId(clientRequestId2);
        this.setCorrelationId(correlationId2);
        this.setTransactionId(transactionId2);
        this.setClientIpAddress(clientIpAddress2);
        this.setLatitude(latitude2);
        this.setLongitude(longitude2);
        this.setNotificationId(string);
        this.setTopic(topic);
    }

    protected String clientId() {
        return this.clientId;
    }

    protected void setClientId(String clientId) {
        this.assertArgumentNotNull(clientId, "The clientId is required.");
        this.clientId = clientId;
    }

    protected void setClientRequestId(String clientRequestId) {
        this.assertArgumentNotNull(clientRequestId, "The clientRequestId is required.");
        this.clientRequestId = clientRequestId;
    }

    protected void setEvent(DomainEvent anEvent) {
        this.assertArgumentNotNull(anEvent, "The event is required.");

        this.event = anEvent;
    }

    protected void setCorrelationId(String aCorrelationId) {
        this.assertArgumentNotNull(
                aCorrelationId,
                "The aCorrelationId is required.");
        this.correlationId = aCorrelationId;
    }

    protected void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    protected void setClientIpAddress(String clientIpAddress) {
        this.assertArgumentNotNull(
                clientIpAddress,
                "The clientIpAddress is required.");
        this.clientIpAddress = clientIpAddress;
    }

    protected void setLatitude(String latitude) {
        this.assertArgumentNotNull(latitude, "The latitude is required.");
        this.latitude = latitude;
    }

    protected void setLongitude(String longitude) {
        this.assertArgumentNotNull(longitude, "The longitude is required.");
        this.longitude = longitude;
    }

    protected void setNotificationId(String aNotificationId) {
        this.notificationId = aNotificationId;
    }

    protected void setOccurredOn(Date anOccurredOn) {
        this.occurredOn = anOccurredOn;
    }

    protected void setTopic(String topic) {
        this.assertArgumentNotNull(topic, "The topic is required.");
        this.topic = topic;
    }

    protected void setTypeName(String aTypeName) {
        this.assertArgumentNotEmpty(aTypeName, "The type name is required.");
        this.assertArgumentLength(
                aTypeName,
                200,
                "The type name must be 200 characters or less.");

        this.typeName = aTypeName;
    }

    private void setVersion(int aVersion) {
        this.version = aVersion;
    }
}
