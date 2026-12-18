package com.integra.customermgmt.integration.personApplicationServices.updateCustomField.flow;

import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.changeCustomFieldCommand;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.fields;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.personRow;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.seedPerson;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.seedPmField;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.uid;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.integra.customermgmt.application.KYC.Person.PersonApplicationServices;
import com.integra.customermgmt.domain.model.KYC.MobileNumber;
import com.integra.customermgmt.domain.model.KYC.Person.Person;
import com.integra.customermgmt.domain.model.KYC.Person.PersonID;
import com.integra.customermgmt.domain.model.KYC.Person.PersonRepository;
import com.integra.customermgmt.domain.model.ProgramManagerId;
import com.integra.customermgmt.integration.support.AbstractIntegrationTest;
import com.integra.customermgmt.integration.support.PersonApplicationServicesStubs;

class PersonApplicationServicesUpdateCustomFieldEntityExistenceIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private PersonApplicationServices service;

    @Autowired
    private PersonRepository personRepository;

    // ─── Person ───

    /**
     * After "pan" = "ABCDE1234F" is added to a person who held only "State" = "KA", the person still exists
     * for its program manager and is found both by person id and by mobile number. Both lookups return the
     * person with the new "pan" value and the original "State", so every repository read sees the update.
     */
    @Test
    void updateCustomField_afterAddingPan_personIsFoundByIdAndMobileWithTheNewValue() {
        // the person holds only State; the PM defines pan
        String pm = uid("pm");
        seedPmField(jdbc, pm, "State", "TEXT");
        seedPmField(jdbc, pm, "pan", "TEXT");
        String person = seedPerson(jdbc, pm, fields("State", "KA"), Map.of());
        String mobile = (String) personRow(jdbc, pm, person).get("mobile_number");
        PersonApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // add pan
        service.updateCustomField(changeCustomFieldCommand(pm, person, "pan", "ABCDE1234F"));

        // the person exists for the PM
        assertThat(personRepository.existsByProgramManagerIdAndPersonId(pm, person)).isTrue();

        // lookup by person id returns the new value next to State
        Person byId = personRepository.getPersonByPersonIDAndProgramManagerId(new PersonID(person), new ProgramManagerId(pm));
        assertThat(byId.personID().id()).isEqualTo(person);
        assertThat(byId.customFields()).containsEntry("pan", "ABCDE1234F").containsEntry("State", "KA");

        // lookup by the natural key (mobile number) resolves the same updated person
        Person byMobile = personRepository.findByMobileNumberAndProgramManagerId(new MobileNumber(mobile, "91"), new ProgramManagerId(pm));
        assertThat(byMobile.personID().id()).isEqualTo(person);
        assertThat(byMobile.customFields()).containsEntry("pan", "ABCDE1234F");
    }

    /**
     * Existence checks for an unknown person id, and for a real person id asked under a different program
     * manager, both answer false instead of throwing. Persons are scoped to their program manager, which is
     * why the update rejects a person that does not exist for the PM.
     */
    @Test
    void updateCustomField_existenceCheck_isFalseForUnknownPersonAndForAnotherProgramManager() {
        // one person of one PM
        String pm = uid("pm");
        String person = seedPerson(jdbc, pm);

        // an unknown id and the same id under another PM are both absent
        assertThat(personRepository.existsByProgramManagerIdAndPersonId(pm, uid("missing"))).isFalse();
        assertThat(personRepository.existsByProgramManagerIdAndPersonId(uid("other-pm"), person)).isFalse();
    }
}
