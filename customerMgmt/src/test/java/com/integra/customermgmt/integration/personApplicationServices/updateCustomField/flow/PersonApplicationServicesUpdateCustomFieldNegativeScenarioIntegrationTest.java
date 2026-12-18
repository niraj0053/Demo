package com.integra.customermgmt.integration.personApplicationServices.updateCustomField.flow;

import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.changeCustomFieldCommand;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.fields;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.outboxEventTypes;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.personRow;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.personRows;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.seedPerson;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.seedPmField;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.uid;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;
import java.util.NoSuchElementException;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.integra.common.exception.NotActiveException;
import com.integra.customermgmt.application.KYC.Person.PersonApplicationServices;
import com.integra.customermgmt.integration.support.AbstractIntegrationTest;
import com.integra.customermgmt.integration.support.PersonApplicationServicesStubs;
import com.integra.customermgmt.integration.support.RestProgramManagerServiceStubs;

class PersonApplicationServicesUpdateCustomFieldNegativeScenarioIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private PersonApplicationServices service;

    /**
     * The program manager has defined only "State", and the request names "pan". The request is rejected
     * with CUSTOM_FIELD_ID_NOT_EXISTS, because a value can only be set for a field the PM has defined. The
     * person row and the outbox are unchanged.
     */
    @Test
    void updateCustomField_withFieldNotDefinedForPm_isRejectedAndPersonIsUnchanged() {
        // the PM defines State only; the person holds State
        String pm = uid("pm");
        seedPmField(jdbc, pm, "State", "TEXT");
        String person = seedPerson(jdbc, pm, fields("State", "KA"), Map.of());
        var before = personRow(jdbc, pm, person);
        PersonApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // pan is not defined for this PM
        assertThatThrownBy(() -> service.updateCustomField(changeCustomFieldCommand(pm, person, "pan", "ABCDE1234F")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("CUSTOM_FIELD_ID_NOT_EXISTS");

        // nothing changed
        assertThat(personRow(jdbc, pm, person)).isEqualTo(before);
        assertThat(outboxEventTypes(jdbc, pm)).isEmpty();
    }

    /**
     * "pan" is defined, but only under another program manager. Setting it on a person of this PM is
     * rejected with CUSTOM_FIELD_ID_NOT_EXISTS, so field definitions never leak across program managers, and
     * the person is unchanged.
     */
    @Test
    void updateCustomField_withFieldDefinedOnlyForAnotherPm_isRejectedAndPersonIsUnchanged() {
        // pan exists only for another PM
        String pm = uid("pm");
        String otherPm = uid("pm");
        seedPmField(jdbc, otherPm, "pan", "TEXT");
        String person = seedPerson(jdbc, pm);
        var before = personRow(jdbc, pm, person);
        PersonApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // the field is not defined for this PM
        assertThatThrownBy(() -> service.updateCustomField(changeCustomFieldCommand(pm, person, "pan", "ABCDE1234F")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("CUSTOM_FIELD_ID_NOT_EXISTS");

        // nothing changed
        assertThat(personRow(jdbc, pm, person)).isEqualTo(before);
        assertThat(outboxEventTypes(jdbc, pm)).isEmpty();
    }

    /**
     * The program-manager service reports the PM as not active ("false"). The request is rejected with
     * PM_NOT_ACTIVE before any custom-field check, and the person and outbox are unchanged.
     */
    @Test
    void updateCustomField_whenPmIsNotActive_isRejectedWithPmNotActive() {
        // the PM is inactive
        String pm = uid("pm");
        seedPmField(jdbc, pm, "pan", "TEXT");
        String person = seedPerson(jdbc, pm);
        var before = personRow(jdbc, pm, person);
        RestProgramManagerServiceStubs.pmInactive(mockServerClient, pm);

        // the request is rejected
        assertThatThrownBy(() -> service.updateCustomField(changeCustomFieldCommand(pm, person, "pan", "ABCDE1234F")))
                .isInstanceOf(NotActiveException.class)
                .hasMessage("PM_NOT_ACTIVE");

        // nothing changed
        assertThat(personRow(jdbc, pm, person)).isEqualTo(before);
        assertThat(outboxEventTypes(jdbc, pm)).isEmpty();
    }

    /**
     * The request names a person id that does not exist for the program manager. It is rejected with
     * PERSON_ID_NOT_EXISTS, and no person of that PM is created or modified.
     */
    @Test
    void updateCustomField_whenPersonDoesNotExistForPm_isRejectedWithPersonIdNotExists() {
        // the PM has one other person; the requested id does not exist
        String pm = uid("pm");
        seedPmField(jdbc, pm, "pan", "TEXT");
        seedPerson(jdbc, pm);
        var before = personRows(jdbc, pm);
        PersonApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // the request is rejected
        assertThatThrownBy(() -> service.updateCustomField(changeCustomFieldCommand(pm, uid("missing"), "pan", "ABCDE1234F")))
                .isInstanceOf(NoSuchElementException.class)
                .hasMessage("PERSON_ID_NOT_EXISTS");

        // no person was created or changed
        assertThat(personRows(jdbc, pm)).isEqualTo(before);
        assertThat(outboxEventTypes(jdbc, pm)).isEmpty();
    }

    /**
     * "State" is a LIST field, which requires a list of strings, and the request sets it to the plain string
     * "MH". The request is rejected with INVALID_CUSTOM_FIELD_VALUE and the person's stored list value is
     * unchanged.
     */
    @Test
    void updateCustomField_withPlainStringForListField_isRejectedWithInvalidCustomFieldValue() {
        // State is a LIST field and the person holds ["KA"]
        String pm = uid("pm");
        seedPmField(jdbc, pm, "State", "LIST");
        String person = seedPerson(jdbc, pm, fields("State", java.util.List.of("KA")), Map.of());
        var before = personRow(jdbc, pm, person);
        PersonApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // a plain String is not a valid LIST value
        assertThatThrownBy(() -> service.updateCustomField(changeCustomFieldCommand(pm, person, "State", "MH")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("INVALID_CUSTOM_FIELD_VALUE");

        // nothing changed
        assertThat(personRow(jdbc, pm, person)).isEqualTo(before);
        assertThat(outboxEventTypes(jdbc, pm)).isEmpty();
    }

    /**
     * "pan" is a unique field (searchable on SK3) and another person of the same program manager already
     * holds "ABCDE1234F". Setting the same value on this person is rejected with
     * CUSTOM_FIELD_VALUE_ALREADY_EXIST, and neither person changes.
     */
    @Test
    void updateCustomField_withUniqueValueHeldByAnotherPerson_isRejectedWithValueAlreadyExist() {
        // another person of the PM holds pan = ABCDE1234F
        String pm = uid("pm");
        seedPmField(jdbc, pm, "pan", "TEXT", true, true, "SK3");
        seedPerson(jdbc, pm, fields("pan", "ABCDE1234F"), Map.of("SK3", "ABCDE1234F"));
        String person = seedPerson(jdbc, pm);
        var before = personRows(jdbc, pm);
        PersonApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // the duplicate value is rejected
        assertThatThrownBy(() -> service.updateCustomField(changeCustomFieldCommand(pm, person, "pan", "ABCDE1234F")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("CUSTOM_FIELD_VALUE_ALREADY_EXIST");

        // neither person changed
        assertThat(personRows(jdbc, pm)).isEqualTo(before);
        assertThat(outboxEventTypes(jdbc, pm)).isEmpty();
    }
}
