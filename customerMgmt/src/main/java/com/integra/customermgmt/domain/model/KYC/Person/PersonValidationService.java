package com.integra.customermgmt.domain.model.KYC.Person;

import com.integra.common.AssertionConcern;
import com.integra.customermgmt.domain.model.ProgramManagerId;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;

public class PersonValidationService extends AssertionConcern {

    private final PersonRepository personRepository;

    public PersonValidationService(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    public void assertPersonIsActive(
            PersonID personID,
            ProgramManagerId programManagerId) {

        Person person = personRepository.getPersonByPersonIDAndProgramManagerId(
                personID,
                programManagerId);

        Boolean isPersonActive = person.currentStatus().isActive();

        this.assertStateTrue(
                isPersonActive,
                DefinedErrorCodes.ErrorCodes.PERSON_NOT_ACTIVE.toString());
    }
}

