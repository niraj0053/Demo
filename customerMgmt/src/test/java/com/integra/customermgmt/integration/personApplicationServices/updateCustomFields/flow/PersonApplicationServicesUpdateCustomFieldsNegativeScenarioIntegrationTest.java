package com.integra.customermgmt.integration.personApplicationServices.updateCustomFields.flow;

import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.changeCustomFieldsCommand;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.fields;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.list;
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

class PersonApplicationServicesUpdateCustomFieldsNegativeScenarioIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private PersonApplicationServices service;

    /**
     * The request sets the valid, defined "pan" first and then "ghost", which the program manager has not
     * defined. The whole request is rejected with CUSTOM_FIELD_ID_NOT_EXISTS and the valid "pan" entry is not
     * applied either: every entry is validated before any is applied, so the person row is unchanged.
     */
    @Test
    void updateCustomFields_withOneUndefinedField_isRejectedAndAppliesNoEntry() {
        // pan is defined, ghost is not; the person holds State
        String pm = uid("pm");
        seedPmField(jdbc, pm, "pan", "TEXT");
        seedPmField(jdbc, pm, "State", "TEXT");
        String person = seedPerson(jdbc, pm, fields("State", "KA"), Map.of());
        var before = personRow(jdbc, pm, person);
        PersonApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // the valid entry comes first, the undefined one second
        assertThatThrownBy(() -> service.updateCustomFields(changeCustomFieldsCommand(pm, person,
                fields("pan", "ABCDE1234F", "ghost", "boo"))))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("CUSTOM_FIELD_ID_NOT_EXISTS");

        // no entry was applied
        assertThat(personRow(jdbc, pm, person)).isEqualTo(before);
        assertThat(outboxEventTypes(jdbc, pm)).isEmpty();
    }

    /**
     * The request sets a valid "pan" and gives the TEXT field "city" a list value ["Mysuru"]. The whole
     * request is rejected with INVALID_CUSTOM_FIELD_VALUE, because TEXT requires a String, and the valid
     * "pan" entry is not applied.
     */
    @Test
    void updateCustomFields_withListValueForTextField_isRejectedWithInvalidCustomFieldValueAndAppliesNoEntry() {
        // pan and city are TEXT fields
        String pm = uid("pm");
        seedPmField(jdbc, pm, "pan", "TEXT");
        seedPmField(jdbc, pm, "city", "TEXT");
        String person = seedPerson(jdbc, pm);
        var before = personRow(jdbc, pm, person);
        PersonApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // city gets a list
        assertThatThrownBy(() -> service.updateCustomFields(changeCustomFieldsCommand(pm, person,
                fields("pan", "ABCDE1234F", "city", list("Mysuru")))))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("INVALID_CUSTOM_FIELD_VALUE");

        // no entry was applied
        assertThat(personRow(jdbc, pm, person)).isEqualTo(before);
        assertThat(outboxEventTypes(jdbc, pm)).isEmpty();
    }

    /**
     * The LIST field "State" is given the plain string "MH" in a request that also sets a valid "pan". The
     * request is rejected with INVALID_CUSTOM_FIELD_VALUE, because LIST requires a list of strings, and the
     * person keeps "State" = ["KA"] without "pan".
     */
    @Test
    void updateCustomFields_withPlainStringForListField_isRejectedWithInvalidCustomFieldValueAndAppliesNoEntry() {
        // State is a LIST held as ["KA"]
        String pm = uid("pm");
        seedPmField(jdbc, pm, "pan", "TEXT");
        seedPmField(jdbc, pm, "State", "LIST");
        String person = seedPerson(jdbc, pm, fields("State", list("KA")), Map.of());
        var before = personRow(jdbc, pm, person);
        PersonApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // State gets a plain String
        assertThatThrownBy(() -> service.updateCustomFields(changeCustomFieldsCommand(pm, person,
                fields("pan", "ABCDE1234F", "State", "MH"))))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("INVALID_CUSTOM_FIELD_VALUE");

        // no entry was applied
        assertThat(personRow(jdbc, pm, person)).isEqualTo(before);
        assertThat(outboxEventTypes(jdbc, pm)).isEmpty();
    }

    /**
     * "pan" is defined only under another program manager. A request for a person of this PM that sets it
     * is rejected with CUSTOM_FIELD_ID_NOT_EXISTS and the person is unchanged.
     */
    @Test
    void updateCustomFields_withFieldDefinedOnlyForAnotherPm_isRejectedAndPersonIsUnchanged() {
        // pan exists only for another PM
        String pm = uid("pm");
        seedPmField(jdbc, uid("pm"), "pan", "TEXT");
        String person = seedPerson(jdbc, pm);
        var before = personRow(jdbc, pm, person);
        PersonApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // rejected for this PM
        assertThatThrownBy(() -> service.updateCustomFields(changeCustomFieldsCommand(pm, person, fields("pan", "ABCDE1234F"))))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("CUSTOM_FIELD_ID_NOT_EXISTS");

        // nothing changed
        assertThat(personRow(jdbc, pm, person)).isEqualTo(before);
        assertThat(outboxEventTypes(jdbc, pm)).isEmpty();
    }

    /**
     * The unique field "pan" (searchable on SK3) already holds "ABCDE1234F" on another person of the same
     * program manager. A request that sets a valid "city" and that duplicate "pan" is rejected with
     * CUSTOM_FIELD_VALUE_ALREADY_EXIST, and neither person changes.
     */
    @Test
    void updateCustomFields_withUniqueValueHeldByAnotherPerson_isRejectedAndAppliesNoEntry() {
        // another person holds pan = ABCDE1234F
        String pm = uid("pm");
        seedPmField(jdbc, pm, "pan", "TEXT", true, true, "SK3");
        seedPmField(jdbc, pm, "city", "TEXT");
        seedPerson(jdbc, pm, fields("pan", "ABCDE1234F"), Map.of("SK3", "ABCDE1234F"));
        String person = seedPerson(jdbc, pm);
        var before = personRows(jdbc, pm);
        PersonApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // city is valid, pan duplicates another person's value
        assertThatThrownBy(() -> service.updateCustomFields(changeCustomFieldsCommand(pm, person,
                fields("city", "Mysuru", "pan", "ABCDE1234F"))))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("CUSTOM_FIELD_VALUE_ALREADY_EXIST");

        // neither person changed
        assertThat(personRows(jdbc, pm)).isEqualTo(before);
        assertThat(outboxEventTypes(jdbc, pm)).isEmpty();
    }

    /**
     * The program-manager service reports the PM as not active. The request is rejected with PM_NOT_ACTIVE
     * and the person and outbox are unchanged.
     */
    @Test
    void updateCustomFields_whenPmIsNotActive_isRejectedWithPmNotActive() {
        // the PM is inactive
        String pm = uid("pm");
        seedPmField(jdbc, pm, "pan", "TEXT");
        String person = seedPerson(jdbc, pm);
        var before = personRow(jdbc, pm, person);
        RestProgramManagerServiceStubs.pmInactive(mockServerClient, pm);

        // rejected
        assertThatThrownBy(() -> service.updateCustomFields(changeCustomFieldsCommand(pm, person, fields("pan", "ABCDE1234F"))))
                .isInstanceOf(NotActiveException.class)
                .hasMessage("PM_NOT_ACTIVE");

        // nothing changed
        assertThat(personRow(jdbc, pm, person)).isEqualTo(before);
        assertThat(outboxEventTypes(jdbc, pm)).isEmpty();
    }

    /**
     * The request names a person id that does not exist for the program manager. It is rejected with
     * PERSON_ID_NOT_EXISTS and no person of the PM is created or modified.
     */
    @Test
    void updateCustomFields_whenPersonDoesNotExistForPm_isRejectedWithPersonIdNotExists() {
        // the PM has one other person; the requested id does not exist
        String pm = uid("pm");
        seedPmField(jdbc, pm, "pan", "TEXT");
        seedPerson(jdbc, pm);
        var before = personRows(jdbc, pm);
        PersonApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // rejected
        assertThatThrownBy(() -> service.updateCustomFields(changeCustomFieldsCommand(pm, uid("missing"), fields("pan", "ABCDE1234F"))))
                .isInstanceOf(NoSuchElementException.class)
                .hasMessage("PERSON_ID_NOT_EXISTS");

        // nothing changed
        assertThat(personRows(jdbc, pm)).isEqualTo(before);
        assertThat(outboxEventTypes(jdbc, pm)).isEmpty();
    }
}
