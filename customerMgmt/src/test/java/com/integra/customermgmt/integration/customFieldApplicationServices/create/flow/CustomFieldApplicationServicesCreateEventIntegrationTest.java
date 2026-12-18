package com.integra.customermgmt.integration.customFieldApplicationServices.create.flow;

import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.*;
import static com.integra.customermgmt.integration.support.IntegrationTestSchema.FORCE_OUTBOX_FAILURE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;

import com.fasterxml.jackson.databind.JsonNode;
import com.integra.common.infrastrure.exception.customException.JDBCQueryExecutionException;
import com.integra.customermgmt.application.KYC.CustomField.CustomFieldApplicationServices;
import com.integra.customermgmt.domain.model.KYC.CustomFields.CustomFieldId;
import com.integra.customermgmt.domain.model.KYC.CustomFields.CustomFieldRepository;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;
import com.integra.customermgmt.integration.support.AbstractIntegrationTest;
import com.integra.customermgmt.integration.support.IntegrationTestFixtures.OutboxEvent;

class CustomFieldApplicationServicesCreateEventIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private CustomFieldApplicationServices service;

    @Autowired
    private CustomFieldRepository repository;

    /**
     * Creating the unique, searchable global field "pan" records exactly one unpublished CustomFieldCreated
     * row in the outbox, with version 1, the command's correlation and transaction ids and a payload equal
     * to the stored definition. Consumers learn about the field only through this event, so it must match
     * what was saved.
     */
    @Test
    void create_whenFieldIsCreated_recordsExactlyOneCreatedEventMatchingTheStoredDefinition() {
        // create the field with a command whose ids we keep
        String id = uid("cf");
        var command = createGlobalFieldCommand(id, "TEXT", true, true, "GLOBAL", "Permanent account number");
        service.create(command);

        // exactly one created event for this field, not yet relayed
        var events = outboxEvents(jdbc, id, CUSTOM_FIELD_CREATED_TYPE);
        assertThat(events).hasSize(1);
        OutboxEvent event = events.get(0);
        assertThat(event.published()).isFalse();

        // the envelope names the type and carries the request metadata
        assertThat(event.notification().path("typeName").asText()).isEqualTo(CUSTOM_FIELD_CREATED_TYPE);
        assertThat(event.notification().path("correlationId").asText()).isEqualTo(command.correlationId);
        assertThat(event.notification().path("transactionId").asText()).isEqualTo(command.transactionId);
        assertThat(event.notification().path("event").path("eventVersion").asInt()).isEqualTo(1);

        // the payload is the created definition field by field
        JsonNode payload = event.payload();
        assertThat(payload.path("customFieldId").path("id").asText()).isEqualTo(id);
        assertThat(payload.path("dataType").asText()).isEqualTo("TEXT");
        assertThat(payload.path("name").asText()).isEqualTo(id + "-name");
        assertThat(payload.path("description").asText()).isEqualTo("Permanent account number");
        assertThat(payload.path("isSearchable").asBoolean()).isTrue();
        assertThat(payload.path("isUnique").asBoolean()).isTrue();
        assertThat(payload.path("searchScope").asText()).isEqualTo("GLOBAL");

        // no other event type mentions this field
        assertThat(outboxEventTypes(jdbc, id)).containsExactly(CUSTOM_FIELD_CREATED_TYPE);
    }

    /**
     * Two fields are created in two calls and the outbox then holds one created event per field with
     * distinct event ids, so each call publishes once and nothing is duplicated.
     */
    @Test
    void create_twoFields_recordsOneCreatedEventPerField() {
        // two unique ids
        String a = uid("cf-a");
        String b = uid("cf-b");

        // create both
        service.create(createGlobalFieldCommand(a, "TEXT", false, false, "NA", "first"));
        service.create(createGlobalFieldCommand(b, "TEXT", false, false, "NA", "second"));

        // one event each, with different event ids
        var eventsA = outboxEvents(jdbc, a, CUSTOM_FIELD_CREATED_TYPE);
        var eventsB = outboxEvents(jdbc, b, CUSTOM_FIELD_CREATED_TYPE);
        assertThat(eventsA).hasSize(1);
        assertThat(eventsB).hasSize(1);
        assertThat(eventsA.get(0).eventId()).isNotEqualTo(eventsB.get(0).eventId());
        assertThat(outboxEventTypes(jdbc, a)).hasSize(1);
        assertThat(outboxEventTypes(jdbc, b)).hasSize(1);
    }

    /**
     * The field already exists and a duplicate create is rejected with CUSTOM_FIELD_ALREADY_EXISTS. The spec
     * defines no failure event, so no event of any type is recorded for the field.
     */
    @Test
    void create_whenFieldAlreadyExists_recordsNoEvent() {
        // existing field seeded directly, so it brings no event
        String id = uid("cf");
        seedGlobalField(jdbc, id, "TEXT");

        // the duplicate is rejected
        assertThatThrownBy(() -> service.create(createGlobalFieldCommand(id, "TEXT", false, false, "NA", "dup")))
                .isInstanceOf(DuplicateKeyException.class)
                .hasMessage(DefinedErrorCodes.ErrorCodes.CUSTOM_FIELD_ALREADY_EXISTS.toString());

        // nothing in the outbox
        assertThat(outboxEventTypes(jdbc, id)).isEmpty();
    }

    /**
     * A unique field that is not searchable is rejected with UNIQUE_FIELD_MUST_BE_SEARCHABLE. No event is
     * recorded, so consumers never hear about a field that was not created.
     */
    @Test
    void create_whenUniqueButNotSearchable_recordsNoEvent() {
        // unique id
        String id = uid("cf");

        // the rule violation is rejected
        assertThatThrownBy(() -> service.create(createGlobalFieldCommand(id, "TEXT", false, true, "NA", "pan")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage(DefinedErrorCodes.ErrorCodes.UNIQUE_FIELD_MUST_BE_SEARCHABLE.toString());

        // no event
        assertThat(outboxEventTypes(jdbc, id)).isEmpty();
    }
}
