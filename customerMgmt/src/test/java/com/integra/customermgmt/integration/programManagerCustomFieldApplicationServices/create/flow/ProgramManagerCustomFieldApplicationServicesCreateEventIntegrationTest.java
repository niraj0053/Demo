package com.integra.customermgmt.integration.programManagerCustomFieldApplicationServices.create.flow;

import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.PM_CUSTOM_FIELD_CREATED_TYPE;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.createFieldCommand;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.outboxEventTypes;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.outboxEvents;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.pmField;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.seedPmField;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.uid;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;

import com.fasterxml.jackson.databind.JsonNode;
import com.integra.common.exception.NotActiveException;
import com.integra.customermgmt.application.KYC.CustomField.ProgramManager.ProgramManagerCustomFieldApplicationServices;
import com.integra.customermgmt.application.KYC.CustomField.ProgramManager.command.CreateProgramManagerCustomFieldCommand;
import com.integra.customermgmt.integration.support.AbstractIntegrationTest;
import com.integra.customermgmt.integration.support.IntegrationTestFixtures.OutboxEvent;
import com.integra.customermgmt.integration.support.ProgramManagerCustomFieldApplicationServicesStubs;

class ProgramManagerCustomFieldApplicationServicesCreateEventIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private ProgramManagerCustomFieldApplicationServices service;

    /**
     * An active program manager creates the plain TEXT field "pan" (not searchable, not unique). Exactly one
     * ProgramManagerCustomFieldCreated row is written to the outbox, unpublished, carrying version 1, the
     * command's correlation and transaction ids, and a payload equal to the stored "pan" definition. The
     * event is how other services learn about the new field, so it must describe exactly what was saved.
     */
    @Test
    void create_whenFieldIsCreated_recordsExactlyOneCreatedEventMatchingTheStoredDefinition() {
        // the PM is active
        String pm = uid("pm");
        ProgramManagerCustomFieldApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // create pan with a command whose correlation and transaction ids we keep
        CreateProgramManagerCustomFieldCommand command =
                createFieldCommand(pm, "pan", "TEXT", false, false, "Permanent account number");
        service.create(command);

        // exactly one created event for this PM, still waiting to be relayed
        var events = outboxEvents(jdbc, pm, PM_CUSTOM_FIELD_CREATED_TYPE);
        assertThat(events).hasSize(1);
        OutboxEvent event = events.get(0);
        assertThat(event.published()).isFalse();

        // the notification envelope names the event type and carries the command's request metadata
        assertThat(event.notification().path("typeName").asText()).isEqualTo(PM_CUSTOM_FIELD_CREATED_TYPE);
        assertThat(event.notification().path("correlationId").asText()).isEqualTo(command.correlationId);
        assertThat(event.notification().path("transactionId").asText()).isEqualTo(command.transactionId);
        assertThat(event.notification().path("event").path("eventVersion").asInt()).isEqualTo(1);

        // the payload is the created definition, field by field
        JsonNode payload = event.payload();
        assertThat(payload.path("programManagerId").path("id").asText()).isEqualTo(pm);
        assertThat(payload.path("customFieldId").path("id").asText()).isEqualTo("pan");
        assertThat(payload.path("dataType").asText()).isEqualTo("TEXT");
        assertThat(payload.path("name").asText()).isEqualTo("pan-name");
        assertThat(payload.path("description").asText()).isEqualTo("Permanent account number");
        assertThat(payload.path("isSearchable").asBoolean()).isFalse();
        assertThat(payload.path("isUnique").asBoolean()).isFalse();
        assertThat(payload.path("searchScope").asText()).isEqualTo("NA");
        assertThat(payload.path("mappedSearchKey").asText()).isEqualTo("NA");

        // no other event type was recorded for this PM
        assertThat(outboxEventTypes(jdbc, pm)).containsExactly(PM_CUSTOM_FIELD_CREATED_TYPE);
    }

    /**
     * An active program manager creates "pan" as a unique, searchable TEXT field. The single created event
     * carries both flags and the same search key (one of SK1 to SK8) that was stored with the definition.
     * Consumers depend on the event's search key to index the field, so it must match the saved row.
     */
    @Test
    void create_uniqueSearchableField_eventCarriesTheSameSearchKeyAsTheStoredDefinition() {
        // the PM is active
        String pm = uid("pm");
        ProgramManagerCustomFieldApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // create pan as unique and searchable
        service.create(createFieldCommand(pm, "pan", "TEXT", true, true, "Permanent account number"));

        // one created event whose flags and search key equal the stored definition
        var events = outboxEvents(jdbc, pm, PM_CUSTOM_FIELD_CREATED_TYPE);
        assertThat(events).hasSize(1);
        JsonNode payload = events.get(0).payload();
        String storedKey = pmField(jdbc, pm, "pan").orElseThrow().path("mappedSearchKey").asText();
        assertThat(storedKey).matches("SK[1-8]");
        assertThat(payload.path("mappedSearchKey").asText()).isEqualTo(storedKey);
        assertThat(payload.path("isSearchable").asBoolean()).isTrue();
        assertThat(payload.path("isUnique").asBoolean()).isTrue();
        assertThat(payload.path("searchScope").asText()).isEqualTo("PROGRAM_MANAGER");
    }

    /**
     * The same active program manager creates two fields, "pan" then "nickname", in two separate calls.
     * The outbox then holds exactly two created events, one per field, with distinct event ids. Each call
     * publishes once, with no duplicates and no event for a field that was not created.
     */
    @Test
    void create_twoFieldsInTwoCalls_recordsOneCreatedEventPerField() {
        // the PM is active for both calls
        String pm = uid("pm");
        ProgramManagerCustomFieldApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // create pan, then nickname
        service.create(createFieldCommand(pm, "pan", "TEXT", false, false, "Permanent account number"));
        service.create(createFieldCommand(pm, "nickname", "TEXT", false, false, "Preferred name"));

        // two created events, one for each field, each with its own event id
        var events = outboxEvents(jdbc, pm, PM_CUSTOM_FIELD_CREATED_TYPE);
        assertThat(events).hasSize(2);
        assertThat(events).extracting(e -> e.payload().path("customFieldId").path("id").asText())
                .containsExactlyInAnyOrder("pan", "nickname");
        assertThat(events).extracting(OutboxEvent::eventId).doesNotHaveDuplicates();
        assertThat(outboxEventTypes(jdbc, pm)).hasSize(2);
    }

    /**
     * The program-manager service answers successfully but reports the program manager as not active. The
     * create is rejected with PM_NOT_ACTIVE and no event of any type is recorded for the PM. The spec defines
     * no failure event, so downstream consumers must not hear about a field that was never created.
     */
    @Test
    void create_whenProgramManagerIsNotActive_recordsNoEvent() {
        // the PM is reported as not active
        String pm = uid("pm");
        ProgramManagerCustomFieldApplicationServicesStubs.programManagerNotActive(mockServerClient, pm);

        // the create is rejected
        assertThatThrownBy(() -> service.create(
                createFieldCommand(pm, "pan", "TEXT", false, false, "Permanent account number")))
                .isInstanceOf(NotActiveException.class)
                .hasMessage("PM_NOT_ACTIVE");

        // nothing was recorded in the outbox for this PM
        assertThat(outboxEventTypes(jdbc, pm)).isEmpty();
    }

    /**
     * "pan" is already defined for the program manager, and creating it again is rejected with
     * CUSTOM_FIELD_ALREADY_EXISTS. No created event is recorded, so a rejected duplicate never looks like
     * a second creation to consumers.
     */
    @Test
    void create_whenFieldAlreadyExists_recordsNoEvent() {
        // pan already exists (seeded directly, so it brings no event of its own); the PM is active
        String pm = uid("pm");
        seedPmField(jdbc, pm, "pan", "TEXT");
        ProgramManagerCustomFieldApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // the duplicate is rejected
        assertThatThrownBy(() -> service.create(
                createFieldCommand(pm, "pan", "TEXT", false, false, "Permanent account number")))
                .isInstanceOf(DuplicateKeyException.class)
                .hasMessage("CUSTOM_FIELD_ALREADY_EXISTS");

        // nothing was recorded in the outbox for this PM
        assertThat(outboxEventTypes(jdbc, pm)).isEmpty();
    }
}
