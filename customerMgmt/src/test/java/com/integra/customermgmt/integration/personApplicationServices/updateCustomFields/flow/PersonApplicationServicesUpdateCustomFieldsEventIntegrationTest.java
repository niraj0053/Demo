package com.integra.customermgmt.integration.personApplicationServices.updateCustomFields.flow;

import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.CUSTOM_FIELD_CHANGED_TYPE;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.changeCustomFieldsCommand;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.fields;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.list;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.outboxEventTypes;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.outboxEvents;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.personCustomFields;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.personSearchKey;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.personSearchKeys;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.seedPerson;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.seedPmField;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.uid;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.awaitility.Awaitility.await;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.integra.customermgmt.application.KYC.Person.PersonApplicationServices;
import com.integra.customermgmt.integration.support.AbstractIntegrationTest;
import com.integra.customermgmt.integration.support.IntegrationTestFixtures.OutboxEvent;
import com.integra.customermgmt.integration.support.OutboxKafkaRelay;
import com.integra.customermgmt.integration.support.PersonApplicationServicesStubs;

class PersonApplicationServicesUpdateCustomFieldsEventIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private PersonApplicationServices service;

    /**
     * One request sets "pan" = "ABCDE1234F" and "city" = "Mysuru" on a person. Exactly two CustomFieldChanged
     * events are recorded, one per entry, each naming the program manager, the person, its own field and its
     * own value, and each carrying the saved person's custom fields with both new values. No other event is
     * recorded, so every entry is announced once and only once.
     */
    @Test
    void updateCustomFields_withTwoEntries_recordsOneCustomFieldChangedEventPerEntry() {
        // pan and city are defined; the person holds neither
        String pm = uid("pm");
        seedPmField(jdbc, pm, "pan", "TEXT");
        seedPmField(jdbc, pm, "city", "TEXT");
        String person = seedPerson(jdbc, pm);
        PersonApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // set both fields in one request
        service.updateCustomFields(changeCustomFieldsCommand(pm, person, fields("pan", "ABCDE1234F", "city", "Mysuru")));

        // one event per entry, keyed by field, each with its own value
        var events = outboxEvents(jdbc, pm, CUSTOM_FIELD_CHANGED_TYPE);
        assertThat(events).hasSize(2);
        Map<String, String> valueByField = events.stream().collect(Collectors.toMap(
                e -> e.payload().path("customFieldId").asText(), e -> e.payload().path("customFieldValue").asText()));
        assertThat(valueByField).containsOnly(Map.entry("pan", "ABCDE1234F"), Map.entry("city", "Mysuru"));

        // each event names this PM and person and reflects the saved person with both values
        assertThat(events).allSatisfy(e -> {
            assertThat(e.payload().path("programManagerId").path("id").asText()).isEqualTo(pm);
            assertThat(e.payload().path("personID").path("id").asText()).isEqualTo(person);
            assertThat(e.payload().path("customFields").path("pan").asText()).isEqualTo("ABCDE1234F");
            assertThat(e.payload().path("customFields").path("city").asText()).isEqualTo("Mysuru");
        });

        // no other event was recorded
        assertThat(outboxEventTypes(jdbc, pm)).containsOnly(CUSTOM_FIELD_CHANGED_TYPE).hasSize(2);
    }

    /**
     * One request sets a valid "pan" and an undefined field "ghost". The whole request is rejected with
     * CUSTOM_FIELD_ID_NOT_EXISTS and no event is recorded at all, not even for the valid "pan" entry, so a
     * rejected request never announces a partial change.
     */
    @Test
    void updateCustomFields_whenOneEntryIsInvalid_recordsNoEvent() {
        // pan is defined, ghost is not
        String pm = uid("pm");
        seedPmField(jdbc, pm, "pan", "TEXT");
        String person = seedPerson(jdbc, pm);
        PersonApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // the request is rejected
        assertThatThrownBy(() -> service.updateCustomFields(changeCustomFieldsCommand(pm, person,
                fields("pan", "ABCDE1234F", "ghost", "boo"))))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("CUSTOM_FIELD_ID_NOT_EXISTS");

        // nothing was recorded for this PM
        assertThat(outboxEventTypes(jdbc, pm)).isEmpty();
    }

    // ─── Kafka ───

    /**
     * One request sets the searchable "pan" (mapped to SK3) to "ABCDE1234F" and the non-searchable "State" to
     * ["KA", "MH"]. Both CustomFieldChanged events are relayed to Kafka as the CDC outbox router does. The
     * listener sets SK3 to "ABCDE1234F" and dead-letters the "State" event because that field has no search
     * key; no other search key changes and both custom field values stay saved.
     */
    @Test
    void updateCustomFields_withSearchableAndNonSearchableEntries_listenerUpdatesOnlyTheMappedSearchKey() {
        // pan is searchable on SK3, State is a non-searchable LIST; the person holds neither
        String pm = uid("pm");
        seedPmField(jdbc, pm, "pan", "TEXT", true, false, "SK3");
        seedPmField(jdbc, pm, "State", "LIST");
        String person = seedPerson(jdbc, pm);
        var searchKeysBefore = personSearchKeys(jdbc, pm, person);
        // the PM is active for the update and for the listener's own checks
        PersonApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // set both fields in one request
        service.updateCustomFields(changeCustomFieldsCommand(pm, person, fields("pan", "ABCDE1234F", "State", list("KA", "MH"))));

        // relay both recorded events once the listener is ready
        awaitCustomFieldChangedListenerAssigned();
        var events = outboxEvents(jdbc, pm, CUSTOM_FIELD_CHANGED_TYPE);
        assertThat(events).hasSize(2);
        events.forEach(OutboxKafkaRelay::relay);

        // SK3 receives the pan value
        await().atMost(Duration.ofSeconds(30))
                .untilAsserted(() -> assertThat(personSearchKey(jdbc, pm, person, "sk3")).isEqualTo("ABCDE1234F"));

        // the State event is dead-lettered (no search key for a non-searchable field)
        OutboxEvent stateEvent = events.stream()
                .filter(e -> e.payload().path("customFieldId").asText().equals("State")).findFirst().orElseThrow();
        assertThat(OutboxKafkaRelay.awaitDeadLetter(stateEvent.notificationId(), Duration.ofSeconds(60))).isPresent();

        // only SK3 changed; both values are saved
        Map<String, Object> expected = new LinkedHashMap<>(searchKeysBefore);
        expected.put("sk3", "ABCDE1234F");
        assertThat(personSearchKeys(jdbc, pm, person)).isEqualTo(expected);
        assertThat(personCustomFields(jdbc, pm, person).path("pan").asText()).isEqualTo("ABCDE1234F");
        assertThat(personCustomFields(jdbc, pm, person).path("State")).hasSize(2);
    }
}
