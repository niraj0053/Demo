package com.integra.customermgmt.domain.model.KYC.Person;

import com.integra.common.domain.model.ValueObject;
import java.util.Objects;
import lombok.ToString;

/**
 * CustomField
 */
@ToString
public class CustomField extends ValueObject {

    private final String fieldName;
    private final String fieldValue;

    public CustomField(String fieldName, String fieldValue) {
        this.fieldName = fieldName;
        this.fieldValue = fieldValue;
    }

    public String getFieldName() {
        return fieldName;
    }

    public String getFieldValue() {
        return fieldValue;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        CustomField that = (CustomField) obj;
        return (
            Objects.equals(fieldName, that.fieldName) &&
            Objects.equals(fieldValue, that.fieldValue)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(fieldName, fieldValue);
    }

    public CustomField setFieldValue(String fieldValue) {
        return new CustomField(fieldName, fieldValue);
    }

    public CustomField setFieldName(String fieldName) {
        return new CustomField(fieldName, fieldValue);
    }

    public CustomField changeCustomField(String fieldValue) {
        return new CustomField(this.fieldName, fieldValue);
    }
}
