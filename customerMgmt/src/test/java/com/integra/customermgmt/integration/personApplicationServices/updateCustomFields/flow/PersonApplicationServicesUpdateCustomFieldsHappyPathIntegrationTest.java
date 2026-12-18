package com.integra.customermgmt.integration.personApplicationServices.updateCustomFields.flow;

import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.CUSTOM_FIELD_CHANGED_TYPE;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.changeCustomFieldsCommand;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.fields;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.list;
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

class PersonApplicationServicesUpdateCustomFieldsHappyPathIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private PersonApplicationServices service;

    /**
     * The person holds the LIST field "State" = ["KA"] and does not hold the newly defined TEXT field "pan".
     * One request sets "pan" = "ABCDE1234F" and "State" = ["KA", "MH"]. Both values are saved on the person
     * (the missing key is added, the held key is replaced), the untouched "city" keeps its value, search keys
     * and another person are unchanged, and the program-manager check is sent once for the whole request.
     */
    @Test
    void updateCustomFields_withNewPanAndHeldListState_savesBothValuesOnThePerson() {
        // the PM defines pan (TEXT), State (LIST) and city (TEXT); the person holds State and city only
        String pm = uid("pm");
        seedPmField(jdbc, pm, "pan", "TEXT");
        seedPmField(jdbc, pm, "State", "LIST");
        seedPmField(jdbc, pm, "city", "TEXT");
        String person = seedPerson(jdbc, pm, fields("State", list("KA"), "city", "Bengaluru"), Map.of());
        String other = seedPerson(jdbc, pm, fields("State", list("TN")), Map.of());
        var searchKeysBefore = personSearchKeys(jdbc, pm, person);
        var otherBefore = personRow(jdbc, pm, other);
        PersonApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // set pan (new) and State (held) in one request
        service.updateCustomFields(changeCustomFieldsCommand(pm, person,
                fields("pan", "ABCDE1234F", "State", list("KA", "MH"))));

        // both values are saved; city is untouched; no extra key
        JsonNode customFields = personCustomFields(jdbc, pm, person);
        assertThat(customFields.path("pan").asText()).isEqualTo("ABCDE1234F");
        assertThat(customFields.path("State")).hasSize(2);
        assertThat(customFields.path("State").get(0).asText()).isEqualTo("KA");
        assertThat(customFields.path("State").get(1).asText()).isEqualTo("MH");
        assertThat(customFields.path("city").asText()).isEqualTo("Bengaluru");
        assertThat(customFields.size()).isEqualTo(3);

        // search keys and the other person are unchanged; one PM check for the request
        assertThat(personSearchKeys(jdbc, pm, person)).isEqualTo(searchKeysBefore);
        assertThat(personRow(jdbc, pm, other)).isEqualTo(otherBefore);
        RestProgramManagerServiceStubs.verifyIsActiveCalled(mockServerClient, pm, 1);
    }

    /**
     * "pan" is unique and searchable on SK3 and the person already holds "ABCDE1234F" there. A request that
     * re-submits that same "pan" together with a new "city" = "Mysuru" succeeds, because the uniqueness check
     * excludes the person being updated; "pan" is unchanged and "city" is added.
     */
    @Test
    void updateCustomFields_whenSamePersonResubmitsItsOwnUniqueValue_succeeds() {
        // the person holds the unique pan, also stored in SK3; city is defined but not held
        String pm = uid("pm");
        seedPmField(jdbc, pm, "pan", "TEXT", true, true, "SK3");
        seedPmField(jdbc, pm, "city", "TEXT");
        String person = seedPerson(jdbc, pm, fields("pan", "ABCDE1234F"), Map.of("SK3", "ABCDE1234F"));
        PersonApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // re-submit pan and add city
        service.updateCustomFields(changeCustomFieldsCommand(pm, person, fields("pan", "ABCDE1234F", "city", "Mysuru")));

        // pan is unchanged, city is added, SK3 keeps the value, two change events are recorded
        JsonNode customFields = personCustomFields(jdbc, pm, person);
        assertThat(customFields.path("pan").asText()).isEqualTo("ABCDE1234F");
        assertThat(customFields.path("city").asText()).isEqualTo("Mysuru");
        assertThat(personRow(jdbc, pm, person).get("sk3")).isEqualTo("ABCDE1234F");
        assertThat(outboxEvents(jdbc, pm, CUSTOM_FIELD_CHANGED_TYPE)).hasSize(2);
    }
}
