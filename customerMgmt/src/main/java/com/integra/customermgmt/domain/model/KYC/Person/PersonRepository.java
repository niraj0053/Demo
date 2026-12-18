package com.integra.customermgmt.domain.model.KYC.Person;

import com.integra.customermgmt.domain.model.Customer.CIFNumber;
import com.integra.customermgmt.domain.model.KYC.MobileNumber;
import com.integra.customermgmt.domain.model.ProgramManagerId;

/**
 * PersonRepository
 */
public interface PersonRepository {
    public void save(Person aPerson);

    public Person findPersonByCifNumber(
        CIFNumber cifNumber,
        ProgramManagerId programManagerId
    );

    public Boolean existsBymobileNumberAndProgramManagerId(
        MobileNumber mobileNumber,
        ProgramManagerId programManagerId
    );

    public Person findByMobileNumberAndProgramManagerId(
        MobileNumber mobileNumber,
        ProgramManagerId programManagerId
    );

    public Boolean existsByProgramManagerIdAndPersonId(
        String programManagerId,
        String personId
    );

    public Person getPersonByPersonIDAndProgramManagerId(
        PersonID personID,
        ProgramManagerId programManagerId
    );

    public Boolean existsByProgramManagerIdAndSearchKey(
        String programManagerId,
        String searchKey,
        String searhcKeyValue
    );

    public Person getPersonByPersonIDAndProgramManagerId(
        String personID,
        String programManagerId
    );
    public Boolean existsByProgramManagerIdAndCifNumber(
        String programManagerId,
        String cifNumber
    ) ;

    public Boolean existsByProgramManagerIdAndSearchKeyExcludingPerson(
        String programManagerId,
        String searchKey,
        String searchKeyValue,
        String excludePersonId
    );
}
