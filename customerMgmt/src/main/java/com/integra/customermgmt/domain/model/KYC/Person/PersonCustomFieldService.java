package com.integra.customermgmt.domain.model.KYC.Person;

import com.integra.common.AssertionConcern;
import com.integra.customermgmt.domain.model.KYC.CustomFieldServices;
import com.integra.customermgmt.domain.model.KYC.MobileNumber;
import com.integra.customermgmt.domain.model.ProgramManagerId;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;

import java.util.Map;

public class PersonCustomFieldService extends AssertionConcern {

    private final PersonRepository personRepository;
    private final CustomFieldServices customFieldServices;

    public PersonCustomFieldService(
            PersonRepository personRepository,
            CustomFieldServices customFieldServices) {
        this.personRepository = personRepository;
        this.customFieldServices = customFieldServices;
    }

    public static PersonID generatePersonId(
            String id,
            MobileNumber mobileNumber) {
        if (id != null) {
            return new PersonID(id);
        }
        return new PersonID(mobileNumber.number());
    }

    public static PersonID getPersonId(MobileNumber mobileNumber) {
        return new PersonID(mobileNumber.number());
    }

    public Boolean searchKeysExists(
            ProgramManagerId programManagerId,
            String searchKey,
            String searchKeyValue) {
        return personRepository.existsByProgramManagerIdAndSearchKey(
                programManagerId.id(),
                searchKey,
                searchKeyValue);
    }

    public void assertCustomFieldsUnique(
            ProgramManagerId programManagerId,
            Map<String, Object> customFields) {

        if (customFields == null || customFields.isEmpty()) {
            return;
        }

        for (Map.Entry<String, Object> entry : customFields.entrySet()) {
            String customFieldId = entry.getKey();
            Object customFieldValue = entry.getValue();

            if (customFieldServices.isUnique(programManagerId, customFieldId)) {
                assertCustomFieldNotExists(programManagerId, customFieldId, customFieldValue);
            }
        }
    }

    public void assertCustomFieldNotExists(
            ProgramManagerId programManagerId,
            String customFieldId,
            Object customFieldValue) {

        Map<String, String> searchKeysMapping = customFieldServices.getSearchKeysValues(
                programManagerId,
                Map.of(customFieldId, customFieldValue));

        for (Map.Entry<String, String> entry : searchKeysMapping.entrySet()) {
            String searchKey = entry.getKey();
            String searchKeyValue = entry.getValue();

            boolean exists = searchKeysExists(programManagerId, searchKey, searchKeyValue);

            this.assertStateFalse(
                    exists,
                    DefinedErrorCodes.ErrorCodes.CUSTOM_FIELD_VALUE_ALREADY_EXIST.toString());
        }
    }

    public void assertCustomFieldDefined(
            ProgramManagerId programManagerId,
            String customFieldId) {
        this.assertStateTrue(
                customFieldServices.isDefined(programManagerId, customFieldId),
                DefinedErrorCodes.ErrorCodes.CUSTOM_FIELD_ID_NOT_EXISTS.toString());
    }

    public void assertCustomFieldValueValid(
            ProgramManagerId programManagerId,
            String customFieldId,
            Object customFieldValue) {
        assertCustomFieldDefined(programManagerId, customFieldId);
        customFieldServices.validateFieldValue(
                programManagerId,
                customFieldId,
                customFieldValue);
    }

    public Boolean mobileNumberExists(
            ProgramManagerId programManagerId,
            MobileNumber mobileNumber) {
        return personRepository.existsBymobileNumberAndProgramManagerId(
                mobileNumber,
                programManagerId);
    }

    public void assertMobileNumberNotExists(
            ProgramManagerId programManagerId,
            MobileNumber mobileNumber) {
        Boolean exists = mobileNumberExists(programManagerId, mobileNumber);

        this.assertStateFalse(
                exists,
                DefinedErrorCodes.ErrorCodes.MOBILE_NUMBER_ALREADY_EXISTS.toString());
    }

    public void assertUniqueCustomFieldNotExistExcludingPersonId(
            ProgramManagerId programManagerId,
            PersonID personID,
            String customFieldId,
            Object customFieldValue) {

        Boolean isUnique = customFieldServices.isUnique(programManagerId, customFieldId);
        if (!isUnique) {
            return;
        }

        Map<String, String> searchKeysMapping = customFieldServices.getSearchKeysValues(
                programManagerId,
                Map.of(customFieldId, customFieldValue));

        for (Map.Entry<String, String> entry : searchKeysMapping.entrySet()) {
            String searchKey = entry.getKey();
            String searchKeyValue = entry.getValue();

            Boolean exists = personRepository.existsByProgramManagerIdAndSearchKeyExcludingPerson(
                    programManagerId.id(),
                    searchKey,
                    searchKeyValue,
                    personID.id());

            this.assertStateFalse(
                    exists,
                    DefinedErrorCodes.ErrorCodes.CUSTOM_FIELD_VALUE_ALREADY_EXIST.toString());
        }
    }

    public Boolean assertPersonIsActive(
            PersonID personID,
            ProgramManagerId programManagerId) {
        Person person = personRepository.getPersonByPersonIDAndProgramManagerId(
                personID,
                programManagerId);

        Boolean isPersonActive = person.currentStatus().isActive();

        this.assertStateTrue(
                isPersonActive,
                DefinedErrorCodes.ErrorCodes.PERSON_NOT_ACTIVE.toString());

        return isPersonActive;
    }

    public Map<String, Object> findCustomFields(
            ProgramManagerId programManagerId,
            PersonID personID) {
        Person person = personRepository.getPersonByPersonIDAndProgramManagerId(
                personID,
                programManagerId);

        return person.customFields();
    }

    public String findCustomFieldValueById(
            ProgramManagerId programManagerId,
            PersonID personID,
            String customFieldId) {
        Person person = personRepository.getPersonByPersonIDAndProgramManagerId(
                personID,
                programManagerId);

        Map<String, Object> customFields = person.customFields();

        this.assertStateTrue(
                customFields.containsKey(customFieldId),
                DefinedErrorCodes.ErrorCodes.CUSTOM_FIELD_NOT_FOUND.toString());

        return customFields.get(customFieldId).toString();
    }
}