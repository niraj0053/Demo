package com.integra.customermgmt.integration.programManagerCustomFieldApplicationServices.create.flow;

import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.createFieldCommand;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.outboxEventTypes;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.pmField;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.uid;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.integra.customermgmt.application.KYC.CustomField.ProgramManager.ProgramManagerCustomFieldApplicationServices;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;
import com.integra.customermgmt.integration.support.AbstractIntegrationTest;
import com.integra.customermgmt.integration.support.ProgramManagerCustomFieldApplicationServicesStubs;

class ProgramManagerCustomFieldApplicationServicesCreateUniqueNotSearchableIntegrationTest
        extends AbstractIntegrationTest {

    @Autowired
    private ProgramManagerCustomFieldApplicationServices service;

    // ─── negative scenario: unique field must be searchable ───

    /**
     * The program manager creates the TEXT field "pan" as unique but not searchable. Uniqueness is checked
     * through the search-key columns and a non-searchable field has none, so the request is rejected with
     * UNIQUE_FIELD_MUST_BE_SEARCHABLE. Nothing is saved: no "pan" definition exists and no event is recorded
     * in the outbox.
     */
    @Test
    void create_uniqueNotSearchable_isRejectedAndNothingSaved() {
        // the PM is active
        String pm = uid("pm");
        ProgramManagerCustomFieldApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // creating pan as unique and not searchable is rejected
        assertThatThrownBy(() -> service.create(
                createFieldCommand(pm, "pan", "TEXT", false, true, "Permanent account number")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage(DefinedErrorCodes.ErrorCodes.UNIQUE_FIELD_MUST_BE_SEARCHABLE.toString());

        // no definition and no event remain
        assertThat(pmField(jdbc, pm, "pan")).isEmpty();
        assertThat(outboxEventTypes(jdbc, pm)).isEmpty();
    }

    /**
     * The program manager creates the LIST field "narration" as unique. A LIST cannot be searchable, so it
     * could never satisfy the unique-requires-searchable rule; the request is rejected up front with
     * LIST_CUSTOM_FIELD_CAN_NOT_BE_UNIQUE, not with a search-key error. Nothing is saved and no event is
     * recorded in the outbox.
     */
    @Test
    void create_uniqueList_isRejectedAndNothingSaved() {
        // the PM is active
        String pm = uid("pm");
        ProgramManagerCustomFieldApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // creating narration as a unique LIST is rejected with the LIST code
        assertThatThrownBy(() -> service.create(
                createFieldCommand(pm, "narration", "LIST", false, true, "Reason for the transaction")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage(DefinedErrorCodes.ErrorCodes.LIST_CUSTOM_FIELD_CAN_NOT_BE_UNIQUE.toString());

        // no definition and no event remain
        assertThat(pmField(jdbc, pm, "narration")).isEmpty();
        assertThat(outboxEventTypes(jdbc, pm)).isEmpty();
    }
}
