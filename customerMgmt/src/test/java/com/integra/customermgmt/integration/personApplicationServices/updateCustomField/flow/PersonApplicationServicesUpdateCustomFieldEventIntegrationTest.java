package com.integra.customermgmt.integration.personApplicationServices.updateCustomField.flow;

import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.CUSTOM_FIELD_CHANGED_TYPE;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.changeCustomFieldCommand;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.fields;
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
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.integra.customermgmt.application.KYC.Person.PersonApplicationServices;
import com.integra.customermgmt.integration.support.AbstractIntegrationTest;
import com.integra.customermgmt.integration.support.IntegrationTestFixtures.OutboxEvent;
import com.integra.customermgmt.integration.support.OutboxKafkaRelay;
import com.integra.customermgmt.integration.support.PersonApplicationServicesStubs;

class PersonApplicationServicesUpdateCustomFieldEventIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private PersonApplicationServices service;

    /**
     * A person without a "pan" key gets "pan" set to "ABCDE1234F". Exactly one CustomFieldChanged event is
     * recorded in the outbox, in the same transaction as the person save, naming the program manager, the
     * person, the field "pan" and the value "ABCDE1234F". The event carries the person's saved custom fields,
     * which shows it was built from the person after the change; no other event is recorded.
     */
    @Test
    void updateCustomField_whenValueIsSet_recordsExactlyOneCustomFieldChangedEventForThatFieldAndValue() {
        // a PM-defined TEXT field "pan" and a person without it
        String pm = uid("pm");
        seedPmField(jdbc, pm, "pan", "TEXT");
        String person = seedPerson(jdbc, pm);
        PersonApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // set pan = ABCDE1234F
        service.updateCustomField(changeCustomFieldCommand(pm, person, "pan", "ABCDE1234F"));

        // exactly one CustomFieldChanged row, for this PM, person, field and value
        var events = outboxEvents(jdbc, pm, CUSTOM_FIELD_CHANGED_TYPE);
        assertThat(events).hasSize(1);
        OutboxEvent event = events.get(0);
        assertThat(event.payload().path("programManagerId").path("id").asText()).isEqualTo(pm);
        assertThat(event.payload().path("personID").path("id").asText()).isEqualTo(person);
        assertThat(event.payload().path("customFieldId").asText()).isEqualTo("pan");
        assertThat(event.payload().path("customFieldValue").asText()).isEqualTo("ABCDE1234F");
        assertThat(event.notification().path("typeName").asText()).isEqualTo(CUSTOM_FIELD_CHANGED_TYPE);

        // the event reflects the saved person: its custom fields hold the new value
        assertThat(event.payload().path("customFields").path("pan").asText()).isEqualTo("ABCDE1234F");
        assertThat(personCustomFields(jdbc, pm, person).path("pan").asText()).isEqualTo("ABCDE1234F");

        // no other event was recorded for this PM
        assertThat(outboxEventTypes(jdbc, pm)).containsExactly(CUSTOM_FIELD_CHANGED_TYPE);
    }

    /**
     * Setting a value for "pan", which the program manager has not defined, is rejected with
     * CUSTOM_FIELD_ID_NOT_EXISTS. No CustomFieldChanged event, and no event of any other type, is recorded,
     * so downstream consumers never learn about a change that did not happen.
     */
    @Test
    void updateCustomField_whenFieldIsNotDefined_recordsNoEvent() {
        // a person of a PM that has not defined "pan"
        String pm = uid("pm");
        String person = seedPerson(jdbc, pm);
        PersonApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // the change is rejected
        assertThatThrownBy(() -> service.updateCustomField(changeCustomFieldCommand(pm, person, "pan", "ABCDE1234F")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("CUSTOM_FIELD_ID_NOT_EXISTS");

        // nothing was recorded in the outbox for this PM
        assertThat(outboxEventTypes(jdbc, pm)).isEmpty();
    }

    // ─── Kafka ───

    /**
     * "pan" is a searchable field mapped to SK3 and the person's SK3 starts as "na". After "pan" is set to
     * "ABCDE1234F", the CustomFieldChanged outbox row is relayed to its Kafka topic exactly as the CDC outbox
     * router does, and the real search-key listener consumes it. The person's SK3 becomes "ABCDE1234F" and
     * every other search key is unchanged, which is how the new value becomes searchable.
     */
    @Test
    void updateCustomField_onSearchableFieldMappedToSk3_listenerSetsSk3ToTheNewValue() {
        // "pan" is searchable and mapped to SK3; the person has no pan and SK3 = "na"
        String pm = uid("pm");
        seedPmField(jdbc, pm, "pan", "TEXT", true, false, "SK3");
        String person = seedPerson(jdbc, pm);
        var searchKeysBefore = personSearchKeys(jdbc, pm, person);
        // the PM is active for the update and for the listener's own check
        PersonApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // set pan = ABCDE1234F; SK3 is not touched by the update itself
        service.updateCustomField(changeCustomFieldCommand(pm, person, "pan", "ABCDE1234F"));
        assertThat(personSearchKey(jdbc, pm, person, "sk3")).isEqualTo("na");

        // relay the recorded event to Kafka once the listener is ready
        awaitCustomFieldChangedListenerAssigned();
        OutboxKafkaRelay.relay(outboxEvents(jdbc, pm, CUSTOM_FIELD_CHANGED_TYPE).get(0));

        // the listener sets SK3 to the new value; the other search keys keep their values
        await().atMost(Duration.ofSeconds(30))
                .untilAsserted(() -> assertThat(personSearchKey(jdbc, pm, person, "sk3")).isEqualTo("ABCDE1234F"));
        var expected = new java.util.LinkedHashMap<>(searchKeysBefore);
        expected.put("sk3", "ABCDE1234F");
        assertThat(personSearchKeys(jdbc, pm, person)).isEqualTo(expected);
        assertThat(personCustomFields(jdbc, pm, person).path("pan").asText()).isEqualTo("ABCDE1234F");
    }

    /**
     * "nickname" is a non-searchable field. After it is set to "Ash", its CustomFieldChanged event is relayed
     * to Kafka and the listener rejects it (the field has no search key), sending it to the dead-letter topic.
     * The value "Ash" stays saved on the person and none of the eight search keys changes.
     */
    @Test
    void updateCustomField_onNonSearchableField_savesTheValueAndChangesNoSearchKey() {
        // "nickname" is not searchable; the person holds SK3 = "existing" from registration
        String pm = uid("pm");
        seedPmField(jdbc, pm, "nickname", "TEXT");
        String person = seedPerson(jdbc, pm, fields(), Map.of("SK3", "existing"));
        var searchKeysBefore = personSearchKeys(jdbc, pm, person);
        PersonApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // set nickname = Ash
        service.updateCustomField(changeCustomFieldCommand(pm, person, "nickname", "Ash"));

        // relay the recorded event and wait until the listener has dead-lettered it
        awaitCustomFieldChangedListenerAssigned();
        OutboxEvent event = outboxEvents(jdbc, pm, CUSTOM_FIELD_CHANGED_TYPE).get(0);
        OutboxKafkaRelay.relay(event);
        assertThat(OutboxKafkaRelay.awaitDeadLetter(event.notificationId(), Duration.ofSeconds(60))).isPresent();

        // the value is saved and no search key changed
        assertThat(personCustomFields(jdbc, pm, person).path("nickname").asText()).isEqualTo("Ash");
        assertThat(personSearchKeys(jdbc, pm, person)).isEqualTo(searchKeysBefore);
    }
}
