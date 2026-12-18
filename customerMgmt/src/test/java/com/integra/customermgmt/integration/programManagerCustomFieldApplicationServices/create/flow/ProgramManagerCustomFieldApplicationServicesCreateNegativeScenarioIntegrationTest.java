package com.integra.customermgmt.integration.programManagerCustomFieldApplicationServices.create.flow;

import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.createFieldCommand;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.outboxEventTypes;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.pmField;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.pmFieldRows;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.seedPmField;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.seedSearchablePmFieldsOn;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.uid;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;

import com.integra.common.exception.NotActiveException;
import com.integra.customermgmt.application.KYC.CustomField.ProgramManager.ProgramManagerCustomFieldApplicationServices;
import com.integra.customermgmt.application.KYC.CustomField.ProgramManager.command.CreateProgramManagerCustomFieldCommand;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;
import com.integra.customermgmt.integration.support.AbstractIntegrationTest;
import com.integra.customermgmt.integration.support.ProgramManagerCustomFieldApplicationServicesStubs;
import com.integra.customermgmt.integration.support.RestProgramManagerServiceStubs;

class ProgramManagerCustomFieldApplicationServicesCreateNegativeScenarioIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private ProgramManagerCustomFieldApplicationServices service;

    /**
     * The program manager already has a "State" definition, and the program-manager service answers 200 with
     * "false", meaning the PM exists but is not active. Creating "pan" is rejected with PM_NOT_ACTIVE, which is
     * the first rule the method checks. No "pan" definition is stored, "State" is unchanged and no event is
     * recorded, because an inactive program manager may not change its field set.
     */
    @Test
    void create_whenProgramManagerIsNotActive_isRejectedWithPmNotActiveAndNothingChanges() {
        // the PM has one definition and is reported as not active
        String pm = uid("pm");
        seedPmField(jdbc, pm, "State", "TEXT");
        var definitionsBefore = pmFieldRows(jdbc, pm);
        ProgramManagerCustomFieldApplicationServicesStubs.programManagerNotActive(mockServerClient, pm);

        // the create is rejected with PM_NOT_ACTIVE
        assertThatThrownBy(() -> service.create(
                createFieldCommand(pm, "pan", "TEXT", false, false, "Permanent account number")))
                .isInstanceOf(NotActiveException.class)
                .hasMessage(DefinedErrorCodes.ErrorCodes.PM_NOT_ACTIVE.toString());

        // the definitions and the outbox are unchanged
        assertThat(pmFieldRows(jdbc, pm)).isEqualTo(definitionsBefore);
        assertThat(outboxEventTypes(jdbc, pm)).isEmpty();

        // the program-manager check was sent exactly once
        RestProgramManagerServiceStubs.verifyIsActiveCalled(mockServerClient, pm, 1);
    }

    /**
     * "pan" is already defined for this program manager, and a second create for "pan" arrives. It is
     * rejected with CUSTOM_FIELD_ALREADY_EXISTS, the PM's definitions stay exactly as they were and no event
     * is recorded. Without this rule the repository's upsert would silently overwrite the existing definition.
     */
    @Test
    void create_whenFieldAlreadyExistsForProgramManager_isRejectedWithCustomFieldAlreadyExists() {
        // pan already exists for the active PM
        String pm = uid("pm");
        seedPmField(jdbc, pm, "pan", "TEXT");
        var definitionsBefore = pmFieldRows(jdbc, pm);
        ProgramManagerCustomFieldApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // the duplicate is rejected
        assertThatThrownBy(() -> service.create(
                createFieldCommand(pm, "pan", "TEXT", false, false, "Permanent account number")))
                .isInstanceOf(DuplicateKeyException.class)
                .hasMessage(DefinedErrorCodes.ErrorCodes.CUSTOM_FIELD_ALREADY_EXISTS.toString());

        // nothing changed
        assertThat(pmFieldRows(jdbc, pm)).isEqualTo(definitionsBefore);
        assertThat(outboxEventTypes(jdbc, pm)).isEmpty();
    }

    /**
     * The program manager creates "dob" with the data type "NUMBER", while only TEXT and LIST are supported.
     * The request is rejected with INVALID_CUSTOM_FIELD_DATA_TYPE by the application's data-type check, and
     * nothing is stored and no event is recorded.
     */
    @Test
    void create_withUnsupportedDataType_isRejectedWithInvalidCustomFieldDataType() {
        // the PM is active
        String pm = uid("pm");
        ProgramManagerCustomFieldApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // NUMBER is not a supported data type
        assertThatThrownBy(() -> service.create(
                createFieldCommand(pm, "dob", "NUMBER", false, false, "Date of birth")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage(DefinedErrorCodes.ErrorCodes.INVALID_CUSTOM_FIELD_DATA_TYPE.toString());

        // nothing stored, nothing recorded
        assertThat(pmField(jdbc, pm, "dob")).isEmpty();
        assertThat(outboxEventTypes(jdbc, pm)).isEmpty();
    }

    /**
     * The program manager creates "narration" as a LIST that is both unique and searchable. The spec requires
     * the LIST rule to be checked before the searchable rules, so the request is rejected with
     * LIST_CUSTOM_FIELD_CAN_NOT_BE_UNIQUE and not with a search-key or searchable-flag error. Nothing is
     * stored and no event is recorded.
     */
    @Test
    void create_uniqueSearchableList_isRejectedWithListCanNotBeUniqueNotASearchKeyError() {
        // the PM is active
        String pm = uid("pm");
        ProgramManagerCustomFieldApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // a unique, searchable LIST gets the LIST code
        assertThatThrownBy(() -> service.create(
                createFieldCommand(pm, "narration", "LIST", true, true, "Reason for the transaction")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage(DefinedErrorCodes.ErrorCodes.LIST_CUSTOM_FIELD_CAN_NOT_BE_UNIQUE.toString());

        // nothing stored, nothing recorded
        assertThat(pmField(jdbc, pm, "narration")).isEmpty();
        assertThat(outboxEventTypes(jdbc, pm)).isEmpty();
    }

    /**
     * The program manager creates "nickname" as not searchable but with search scope GLOBAL. A non-searchable
     * field may only have scope NA, so the request is rejected with INVALID_SEARCH_SCOPE. Nothing is stored
     * and no event is recorded.
     */
    @Test
    void create_nonSearchableFieldWithGlobalScope_isRejectedWithInvalidSearchScope() {
        // the PM is active
        String pm = uid("pm");
        ProgramManagerCustomFieldApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // not searchable, but scoped GLOBAL
        CreateProgramManagerCustomFieldCommand command =
                createFieldCommand(pm, "nickname", "TEXT", false, false, "Preferred name");
        command.searchScope = "GLOBAL";
        assertThatThrownBy(() -> service.create(command))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage(DefinedErrorCodes.ErrorCodes.INVALID_SEARCH_SCOPE.toString());

        // nothing stored, nothing recorded
        assertThat(pmField(jdbc, pm, "nickname")).isEmpty();
        assertThat(outboxEventTypes(jdbc, pm)).isEmpty();
    }

    /**
     * The program manager already uses all eight search keys, SK1 to SK8, for eight searchable fields, and now
     * creates "pan" as unique and searchable. No search key is free, so the request is rejected with
     * SEARCH_KEY_ASSIGNMENT_LIMIT_EXCEEDED. The eight existing definitions stay unchanged, "pan" is not
     * stored, and no event is recorded.
     */
    @Test
    void create_searchableFieldWhenAllEightSearchKeysAreTaken_isRejectedWithSearchKeyLimitExceeded() {
        // eight searchable definitions hold SK1..SK8 for this active PM
        String pm = uid("pm");
        seedSearchablePmFieldsOn(jdbc, pm, "SK1", "SK2", "SK3", "SK4", "SK5", "SK6", "SK7", "SK8");
        var definitionsBefore = pmFieldRows(jdbc, pm);
        ProgramManagerCustomFieldApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // there is no search key left for pan
        assertThatThrownBy(() -> service.create(
                createFieldCommand(pm, "pan", "TEXT", true, true, "Permanent account number")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage(DefinedErrorCodes.ErrorCodes.SEARCH_KEY_ASSIGNMENT_LIMIT_EXCEEDED.toString());

        // the eight definitions are untouched, pan is absent and nothing was recorded
        assertThat(pmFieldRows(jdbc, pm)).isEqualTo(definitionsBefore).hasSize(8);
        assertThat(outboxEventTypes(jdbc, pm)).isEmpty();
    }
}
