package com.integra.common.notification;

import com.google.gson.JsonObject;
import com.integra.common.media.AbstractJSONMediaReader;
import java.math.BigDecimal;
import java.util.Date;
import java.util.Map;

public class NotificationReader extends AbstractJSONMediaReader {

    private JsonObject event;

    public NotificationReader(String aJSONNotification) {
        super(aJSONNotification);
        if (this.representation().has("event") && this.representation().get("event") != null && !this.representation().get("event").isJsonNull()) {
            this.setEvent(this.representation().get("event").getAsJsonObject());
        } else {
            // If 'event' is missing, treat the root as the event
            this.setEvent(this.representation());
        }
    }

    public NotificationReader(JsonObject aRepresentationObject) {
        super(aRepresentationObject);
        this.setEvent(this.representation().get("event").getAsJsonObject());
    }

    public BigDecimal eventBigDecimalValue(String... aKeys) {
        String stringValue = this.stringValue(this.event(), aKeys);

        return stringValue == null ? null : new BigDecimal(stringValue);
    }

    public Boolean eventBooleanValue(String... aKeys) {
        String stringValue = this.stringValue(this.event(), aKeys);

        return stringValue == null ? null : Boolean.parseBoolean(stringValue);
    }

    public Date eventDateValue(String... aKeys) {
        String stringValue = this.stringValue(this.event(), aKeys);

        return stringValue == null
            ? null
            : new Date(Long.parseLong(stringValue));
    }

    public Double eventDoubleValue(String... aKeys) {
        String stringValue = this.stringValue(this.event(), aKeys);

        return stringValue == null ? null : Double.parseDouble(stringValue);
    }

    public Float eventFloatValue(String... aKeys) {
        String stringValue = this.stringValue(this.event(), aKeys);

        return stringValue == null ? null : Float.parseFloat(stringValue);
    }

    public Integer eventIntegerValue(String... aKeys) {
        String stringValue = this.stringValue(this.event(), aKeys);

        return stringValue == null ? null : Integer.parseInt(stringValue);
    }

    public Long eventLongValue(String... aKeys) {
        String stringValue = this.stringValue(this.event(), aKeys);

        return stringValue == null ? null : Long.parseLong(stringValue);
    }

    public String eventStringValue(String... aKeys) {
        String stringValue = this.stringValue(this.event(), aKeys);

        return stringValue;
    }

    public long correlationId() {
        long correlationId = this.longValue("correlationId");

        return correlationId;
    }

    public String correlationIdAsString() {
        String correlationId = this.stringValue("correlationId");
        return correlationId;
    }

    public long transactionId() {
        long transactionId = this.longValue("transactionId");

        return transactionId;
    }

    public String transactionIdAsString() {
        String transactionId = this.stringValue("transactionId");
        return transactionId;
    }

    public long notificationId() {
        long notificationId = this.longValue("notificationId");

        return notificationId;
    }

    public String notificationIdAsString() {
        String notificationId = this.stringValue("notificationId");

        return notificationId;
    }

    public String clientIpAddress() {
        String clientIpAddress = this.stringValue("clientIpAddress");

        return clientIpAddress;
    }

    public String clientIpAddressAsString() {
        String clientIpAddress = this.stringValue("clientIpAddress");

        return clientIpAddress;
    }

    public String clientRequestIdAsString() {
        String clientRequestId = this.stringValue("clientRequestId");

        return clientRequestId;
    }

    public String clientRequestId() {
        String clientRequestId = this.stringValue("clientRequestId");

        return clientRequestId;
    }

    public String latitude() {
        String latitude = this.stringValue("latitude");

        return latitude;
    }

    public String latitudeAsString() {
        String latitude = this.stringValue("latitude");

        return latitude;
    }

    public String longitude() {
        String longitude = this.stringValue("longitude");

        return longitude;
    }

    public String longitudeAsString() {
        String longitude = this.stringValue("longitude");

        return longitude;
    }

    public String clientIdAsString() {
        String clientId = this.stringValue("clientId");
        
        return clientId;
    }

    public Date occurredOn() {
        long time = this.longValue("occurredOn");

        return new Date(time);
    }

    public String typeName() {
        String typeName = this.stringValue("typeName");

        return typeName;
    }

    public int version() {
        int version = this.integerValue("version");

        return version;
    }


    public JsonObject event() {
        return this.event;
    }

    private void setEvent(JsonObject anEvent) {
        this.event = anEvent;
    }

    public Map<String, String> eventMapValue(String string) {
        JsonObject jsonObject = this.event().get(string).getAsJsonObject();

        return this.mapFrom(jsonObject);
    }

    private Map<String, String> mapFrom(JsonObject jsonObject) {
        Map<String, String> map = new java.util.HashMap<>();
        for (String key : jsonObject.keySet()) {
            map.put(key, jsonObject.get(key).getAsString());
        }
        return map;
    }
}
