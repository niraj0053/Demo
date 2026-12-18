package com.integra.customermgmt.domain.model.KYC;

import com.integra.common.AssertionConcern;
import com.integra.customermgmt.domain.model.KYC.CustomFields.CustomFieldId;
import com.integra.customermgmt.domain.model.KYC.CustomFields.ProgramManager.ProgramManagerCustomField;
import com.integra.customermgmt.domain.model.KYC.CustomFields.ProgramManager.ProgramManagerCustomField.DataType;
import com.integra.customermgmt.domain.model.KYC.CustomFields.ProgramManager.ProgramManagerCustomFieldRepository;
import com.integra.customermgmt.domain.model.ProgramManagerId;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class CustomFieldServices extends AssertionConcern {

    private ProgramManagerCustomFieldRepository programManagerCustomFieldRepository;

    public CustomFieldServices(
            ProgramManagerCustomFieldRepository programManagerCustomFieldRepository) {
        this.programManagerCustomFieldRepository = programManagerCustomFieldRepository;
    }

    public ArrayList<com.integra.customermgmt.domain.model.KYC.Person.CustomField> processCustomFields(
            ProgramManagerId programManagerId,
            Map<String, Object> customFieldMap) {
        ArrayList<com.integra.customermgmt.domain.model.KYC.Person.CustomField> customFields = new ArrayList<>();

        for (Map.Entry<String, Object> entry : customFieldMap.entrySet()) {
            String fieldName = entry.getKey();
            Object fieldValue = entry.getValue();

            ProgramManagerCustomField customFieldDataType = getCustomFieldDataType(programManagerId, fieldName);

            validateField(fieldName, fieldValue, customFieldDataType);
            addCustomFields(customFields, fieldName, fieldValue);
        }

        return customFields;
    }

    public ProgramManagerCustomField getCustomFieldDataType(
            ProgramManagerId programManagerId,
            String fieldName) {
        CustomFieldId customFieldId = new CustomFieldId(fieldName);
        ProgramManagerCustomField customFieldDataType = programManagerCustomFieldRepository.findByIdAndProgramManagerId(
                customFieldId,
                programManagerId);

        this.assertElementExists(
                customFieldDataType != null,
                DefinedErrorCodes.ErrorCodes.CUSTOM_FIELD_NOT_DEFINED.toString());
        return customFieldDataType;
    }

    public Boolean isDefined(
            ProgramManagerId programManagerId,
            String customFieldId) {
        return programManagerCustomFieldRepository.existsByIdAndProgramManagerId(
                new CustomFieldId(customFieldId),
                programManagerId);
    }

    public void validateFieldValue(
            ProgramManagerId programManagerId,
            String fieldName,
            Object fieldValue) {
        ProgramManagerCustomField customField = programManagerCustomFieldRepository.findByIdAndProgramManagerId(
                new CustomFieldId(fieldName),
                programManagerId);
        validateField(fieldName, fieldValue, customField);
    }

    public void validateField(
            String fieldName,
            Object fieldValue,
            ProgramManagerCustomField customFieldDataType) {
        DataType expectedDataType = customFieldDataType.dataType();

        boolean isValid = validateFieldType(expectedDataType, fieldValue);

        if (!isValid) {
            this.assertStateTrue(
                    isValid,
                    DefinedErrorCodes.ErrorCodes.INVALID_CUSTOM_FIELD_VALUE.toString());
        }
    }

    private boolean validateFieldType(
            DataType expectedDataType,
            Object fieldValue) {
        if (expectedDataType == DataType.TEXT) {
            return fieldValue instanceof String;
        } else if (expectedDataType == DataType.LIST) {
            return (fieldValue instanceof List &&
                    ((List<?>) fieldValue).stream()
                            .allMatch(item -> item instanceof String));
        }
        return false;
    }

    private void addCustomFields(
            ArrayList<com.integra.customermgmt.domain.model.KYC.Person.CustomField> customFields,
            String fieldName,
            Object fieldValue) {
        if (fieldValue instanceof List) {
            for (String value : (List<String>) fieldValue) {
                customFields.add(
                        new com.integra.customermgmt.domain.model.KYC.Person.CustomField(
                                fieldName,
                                value));
            }
        } else {
            customFields.add(
                    new com.integra.customermgmt.domain.model.KYC.Person.CustomField(
                            fieldName,
                            (String) fieldValue));
        }
    }

    public Set<String> getAllCustomFieldNames(
            Map<String, Object> customFields) {
        if (customFields == null) {
            return new HashSet<>();
        }
        return customFields.keySet();
    }

    public Boolean customFieldsPresent(
            ProgramManagerId programManagerId,
            Set<String> customFieldNames) {
        Set<ProgramManagerCustomField> mandatoryCustomFields = programManagerCustomFieldRepository
                .findByProgramManagerId(
                        programManagerId);

        if (mandatoryCustomFields.isEmpty()) {
            return true;
        } else {
            Set<String> mandatoryCustomFieldNames = new HashSet<>();
            for (ProgramManagerCustomField aMandatoryCustomField : mandatoryCustomFields) {
                mandatoryCustomFieldNames.add(
                        aMandatoryCustomField.customFieldId().id());
            }
            mandatoryCustomFieldNames.removeAll(customFieldNames);
            return mandatoryCustomFieldNames.isEmpty();
        }
    }

    public Set<String> getListOfAllMappedSearchKeys(
            ProgramManagerId programManagerId) {
        Set<ProgramManagerCustomField> customFields = programManagerCustomFieldRepository.findByProgramManagerId(
                programManagerId);
        Set<String> searchKeys = new HashSet<>();
        for (ProgramManagerCustomField customField : customFields) {
            searchKeys.add(customField.mappedSearchKey().toString());
        }
        return searchKeys;
    }

    public boolean validateDataType(String customFieldDataType) {
        String dataType = customFieldDataType.toUpperCase();
        return dataType.equals(ProgramManagerCustomField.DataType.TEXT.toString())
                || dataType.equals(ProgramManagerCustomField.DataType.LIST.toString());
    }

    public Map<String, String> getCustomFieldToSearchKeyMapping(
            ProgramManagerId programManagerId) {
        Set<ProgramManagerCustomField> customFields = programManagerCustomFieldRepository.findByProgramManagerId(
                programManagerId);
        Map<String, String> customFieldToSearchKeyMapping = new HashMap<>();
        for (ProgramManagerCustomField customField : customFields) {
            if (customField.isSearchable() == true)
                customFieldToSearchKeyMapping.put(
                        customField.customFieldId().id().toString(),
                        customField.mappedSearchKey().toString());
        }
        return customFieldToSearchKeyMapping;
    }

 public Map<String, String> getSearchKeysValues(
            ProgramManagerId programManagerId,
            Map<String, Object> customFields) {
        Map<String, String> customFieldToSearchKeyMapping = getCustomFieldToSearchKeyMapping(programManagerId);

        Map<String, String> searchKeysValues = new HashMap<>();
        for (Map.Entry<String, String> entry : customFieldToSearchKeyMapping.entrySet()) {
            String customFieldId = entry.getKey();
            String searchKey = entry.getValue();
            Object customFieldValue = customFields.get(customFieldId);
            if (customFieldValue != null) {
                searchKeysValues.put(
                        searchKey,
                        customFieldValue.toString());
            }
        }
        return searchKeysValues;
    }

    public boolean isDataTypeValid(
            ProgramManagerId programManagerId,
            CustomFieldId customFieldId) {
        ProgramManagerCustomField customField = programManagerCustomFieldRepository.findByIdAndProgramManagerId(
                customFieldId,
                programManagerId);
        return (customField.dataType() == ProgramManagerCustomField.DataType.TEXT ||
                customField.dataType() == ProgramManagerCustomField.DataType.LIST);
    }

    public boolean isSearchable(
            ProgramManagerId programManagerId,
            String customFieldId) {
        ProgramManagerCustomField customField = programManagerCustomFieldRepository.findByIdAndProgramManagerId(
                new CustomFieldId(customFieldId),
                programManagerId);
        return customField.isSearchable();
    }

    public Boolean isUnique(
            ProgramManagerId programManagerId,
            String customFieldId) {
         ProgramManagerCustomField customField = programManagerCustomFieldRepository.findByIdAndProgramManagerId(
                new CustomFieldId(customFieldId),
                programManagerId);
        return customField.isUnique();

    }

    public String getSearchKeyString(
            ProgramManagerId programManagerId,
            CustomFieldId customFieldId) {
        ProgramManagerCustomField customField = programManagerCustomFieldRepository.findByIdAndProgramManagerId(
                customFieldId,
                programManagerId);
        return customField.mappedSearchKey().toString();
    }

    public Map<String, Object> getMandatoryCustomFields(
            ProgramManagerId programManagerId,
            Map<String, Object> customFields) {
        Set<ProgramManagerCustomField> mandatoryCustomFields = programManagerCustomFieldRepository
                .findByProgramManagerId(programManagerId);

        if (mandatoryCustomFields.isEmpty()) {
            return new HashMap<>();
        }

        Map<String, Object> filteredMandatoryFields = new HashMap<>();
        for (ProgramManagerCustomField mandatoryCustomField : mandatoryCustomFields) {
            String fieldId = mandatoryCustomField.customFieldId().id();
            if (customFields.containsKey(fieldId)) {
                filteredMandatoryFields.put(fieldId, customFields.get(fieldId));
            }
        }

        return filteredMandatoryFields;
    }
}
