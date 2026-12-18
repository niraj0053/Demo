package com.integra.customermgmt.application.KYC.Person.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * CustomFieldsDTO
 */
@ToString
@NoArgsConstructor
public class CustomFieldsDTO {

    @Schema(example = "age")
    private String customFieldId;

    @Schema(example = "30")
    private String customFieldValue;

    public CustomFieldsDTO(String customFieldId, String customFieldValue) {
        setCustomFieldId(customFieldId);
        setCustomFieldValue(customFieldValue);
    }

    public String getCustomFieldId() {
        return customFieldId;
    }

    public void setCustomFieldId(String customFieldId) {
        this.customFieldId = customFieldId;
    }

    public String getCustomFieldValue() {
        return customFieldValue;
    }

    public void setCustomFieldValue(String customFieldValue) {
        this.customFieldValue = customFieldValue;
    }
}
