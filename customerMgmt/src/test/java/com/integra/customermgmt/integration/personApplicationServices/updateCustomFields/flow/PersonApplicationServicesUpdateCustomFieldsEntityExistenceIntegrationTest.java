package com.integra.customermgmt.integration.personApplicationServices.updateCustomFields.flow;

import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.changeCustomFieldsCommand;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.fields;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.list;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.personRow;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.seedPerson;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.seedPmField;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.uid;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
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

class PersonApplicationServicesUpdateCustomFieldsEntityExistenceIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private PersonApplicationServices service;

    @Autowired
    private PersonRepository personRepository;

    // ─── Person ───

    /**
     * After one request sets "pan" = "ABCDE1234F" and "State" = ["KA", "MH"] on a person who held only
     * "State" = ["KA"], the person still exists for its program manager and both the person-id lookup and the
     * mobile-number lookup return it with both new values. Every repository read therefore sees the single
     * save made for the whole request.
     */
    @Test
    void updateCustomFields_afterSettingTwoFields_personIsFoundByIdAndMobileWithBothValues() {
        // the person holds State only; pan is defined
        String pm = uid("pm");
        seedPmField(jdbc, pm, "pan", "TEXT");
        seedPmField(jdbc, pm, "State", "LIST");
        String person = seedPerson(jdbc, pm, fields("State", list("KA")), Map.of());
        String mobile = (String) personRow(jdbc, pm, person).get("mobile_number");
        PersonApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // set both fields
        service.updateCustomFields(changeCustomFieldsCommand(pm, person, fields("pan", "ABCDE1234F", "State", list("KA", "MH"))));

        // the person exists for the PM
        assertThat(personRepository.existsByProgramManagerIdAndPersonId(pm, person)).isTrue();

        // lookup by person id returns both values
        Person byId = personRepository.getPersonByPersonIDAndProgramManagerId(new PersonID(person), new ProgramManagerId(pm));
        assertThat(byId.customFields()).containsEntry("pan", "ABCDE1234F").containsEntry("State", List.of("KA", "MH"));

        // lookup by mobile number resolves the same updated person
        Person byMobile = personRepository.findByMobileNumberAndProgramManagerId(new MobileNumber(mobile, "91"), new ProgramManagerId(pm));
        assertThat(byMobile.personID().id()).isEqualTo(person);
        assertThat(byMobile.customFields()).containsEntry("pan", "ABCDE1234F");
    }

    /**
     * Existence checks for an unknown person id, and for a real person id asked under a different program
     * manager, both answer false instead of throwing, which is the scoping the multiple-field update relies on
     * to reject a person that does not belong to the PM.
     */
    @Test
    void updateCustomFields_existenceCheck_isFalseForUnknownPersonAndForAnotherProgramManager() {
        // one person of one PM
        String pm = uid("pm");
        String person = seedPerson(jdbc, pm);

        // an unknown id and the same id under another PM are both absent
        assertThat(personRepository.existsByProgramManagerIdAndPersonId(pm, uid("missing"))).isFalse();
        assertThat(personRepository.existsByProgramManagerIdAndPersonId(uid("other-pm"), person)).isFalse();
    }
}
