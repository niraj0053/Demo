package com.integra.customermgmt.domain.model.KYC.Person;

import com.integra.common.domain.model.DomainEvent;

import lombok.ToString;

import java.lang.reflect.Field;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@ToString
public class CustomFieldChanged implements DomainEvent {

    private int eventVersion;
    private Date occurredOn;

    private Map<String, Object> eventPayload;

    public CustomFieldChanged(Person person, String customFieldId, Object customFieldValue) {
        this.eventVersion = 1;
        this.occurredOn = new Date();
        this.eventPayload = convertToMap(person);
        this.eventPayload.put("customFieldId", customFieldId);
        this.eventPayload.put("customFieldValue", customFieldValue);
    }

    @Override
    public int eventVersion() {
        return this.eventVersion;
    }

    @Override
    public Date occurredOn() {
        return this.occurredOn;
    }

    public Map<String, Object> geteventPayload() {
        return this.eventPayload;
    }

    private static Map<String, Object> convertToMap(Person person) {
        Map<String, Object> map = new HashMap<>();
        try {
            for (Field field : person.getClass().getDeclaredFields()) {
                field.setAccessible(true); // Allow access to private fields
                map.put(field.getName(), field.get(person));
            }
        } catch (IllegalAccessException e) {
            throw new RuntimeException("Error while converting Person to Map", e);
        }
        return map;
    }
}
