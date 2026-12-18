package com.integra.customermgmt.integration.personApplicationServices.updateCustomField.flow;

import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.CUSTOM_FIELD_CHANGED_TYPE;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.changeCustomFieldCommand;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.fields;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.outboxEvents;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.personCustomFields;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.personRow;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.personSearchKeys;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.seedPerson;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.seedPmField;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.uid;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.fasterxml.jackson.databind.JsonNode;
import com.integra.customermgmt.application.KYC.Person.PersonApplicationServices;
import com.integra.customermgmt.integration.support.AbstractIntegrationTest;
import com.integra.customermgmt.integration.support.PersonApplicationServicesStubs;
import com.integra.customermgmt.integration.support.RestProgramManagerServiceStubs;

class PersonApplicationServicesUpdateCustomFieldHappyPathIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private PersonApplicationServices service;

    /**
     * Person 1001 was registered with "State" = "KA" before the program manager defined the TEXT field
     * "pan", so the person has no "pan" key. Setting "pan" to "ABCDE1234F" adds the key with that value,
     * keeps "State" = "KA", leaves the search keys alone and does not touch another person of the same PM.
     * This is the core of the change: a newly created field can now be given a value on an existing person.
     */
    @Test
    void updateCustomField_whenPersonLacksNewlyDefinedPan_addsPanWithTheGivenValue() {
        // the PM defines State and pan; person 1001 holds only State, another person exists
        String pm = uid("pm");
        seedPmField(jdbc, pm, "State", "TEXT");
        seedPmField(jdbc, pm, "pan", "TEXT");
        String person = seedPerson(jdbc, pm, fields("State", "KA"), Map.of());
        String other = seedPerson(jdbc, pm, fields("State", "TN"), Map.of());
        var searchKeysBefore = personSearchKeys(jdbc, pm, person);
        var otherBefore = personRow(jdbc, pm, other);
        PersonApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // set pan = ABCDE1234F on the person
        service.updateCustomField(changeCustomFieldCommand(pm, person, "pan", "ABCDE1234F"));

        // the person now holds pan = ABCDE1234F next to the unchanged State = KA
        JsonNode customFields = personCustomFields(jdbc, pm, person);
        assertThat(customFields.path("pan").asText()).isEqualTo("ABCDE1234F");
        assertThat(customFields.path("State").asText()).isEqualTo("KA");
        assertThat(customFields.size()).isEqualTo(2);

        // search keys and the other person are untouched
        assertThat(personSearchKeys(jdbc, pm, person)).isEqualTo(searchKeysBefore);
        assertThat(personRow(jdbc, pm, other)).isEqualTo(otherBefore);

        // the program-manager check was sent once
        RestProgramManagerServiceStubs.verifyIsActiveCalled(mockServerClient, pm, 1);
    }

    /**
     * The person already holds "State" = "KA" and "pan" = "ABCDE1234F". Setting "State" to "MH" replaces the
     * old value instead of adding a second entry, and "pan" keeps its value. This shows a held key is
     * changed in place, as before this change.
     */
    @Test
    void updateCustomField_whenPersonHoldsState_replacesStateValue() {
        // the person holds State = KA and pan
        String pm = uid("pm");
        seedPmField(jdbc, pm, "State", "TEXT");
        seedPmField(jdbc, pm, "pan", "TEXT");
        String person = seedPerson(jdbc, pm, fields("State", "KA", "pan", "ABCDE1234F"), Map.of());
        PersonApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // change State to MH
        service.updateCustomField(changeCustomFieldCommand(pm, person, "State", "MH"));

        // State is replaced; pan keeps its value; no extra key appears
        JsonNode customFields = personCustomFields(jdbc, pm, person);
        assertThat(customFields.path("State").asText()).isEqualTo("MH");
        assertThat(customFields.path("pan").asText()).isEqualTo("ABCDE1234F");
        assertThat(customFields.size()).isEqualTo(2);
        RestProgramManagerServiceStubs.verifyIsActiveCalled(mockServerClient, pm, 1);
    }

    /**
     * "pan" is unique and searchable (mapped to SK3), and the person already holds "ABCDE1234F" in both the
     * custom field and SK3. Re-submitting the same value succeeds, because the uniqueness check does not
     * count the person being updated. The value stays "ABCDE1234F" and the change is recorded once.
     */
    @Test
    void updateCustomField_whenSamePersonResubmitsItsOwnUniqueValue_succeeds() {
        // the person holds the unique pan value, also stored in SK3
        String pm = uid("pm");
        seedPmField(jdbc, pm, "pan", "TEXT", true, true, "SK3");
        String person = seedPerson(jdbc, pm, fields("pan", "ABCDE1234F"), Map.of("SK3", "ABCDE1234F"));
        PersonApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // re-submit the same value
        service.updateCustomField(changeCustomFieldCommand(pm, person, "pan", "ABCDE1234F"));

        // the value and SK3 are unchanged and one change event is recorded
        assertThat(personCustomFields(jdbc, pm, person).path("pan").asText()).isEqualTo("ABCDE1234F");
        assertThat(personRow(jdbc, pm, person).get("sk3")).isEqualTo("ABCDE1234F");
        assertThat(outboxEvents(jdbc, pm, CUSTOM_FIELD_CHANGED_TYPE)).hasSize(1);
    }
}
