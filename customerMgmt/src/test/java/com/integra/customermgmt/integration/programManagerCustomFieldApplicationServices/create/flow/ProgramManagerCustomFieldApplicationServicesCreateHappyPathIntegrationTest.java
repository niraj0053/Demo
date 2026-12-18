package com.integra.customermgmt.integration.programManagerCustomFieldApplicationServices.create.flow;

import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.createFieldCommand;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.fields;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.personCustomFields;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.personRows;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.pmField;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.pmFieldCount;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.pmFieldRows;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.seedSearchablePmFieldsOn;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.seedPerson;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.seedPmField;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.uid;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.fasterxml.jackson.databind.JsonNode;
import com.integra.customermgmt.application.KYC.CustomField.ProgramManager.ProgramManagerCustomFieldApplicationServices;
import com.integra.customermgmt.integration.support.AbstractIntegrationTest;
import com.integra.customermgmt.integration.support.ProgramManagerCustomFieldApplicationServicesStubs;
import com.integra.customermgmt.integration.support.RestProgramManagerServiceStubs;

class ProgramManagerCustomFieldApplicationServicesCreateHappyPathIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private ProgramManagerCustomFieldApplicationServices service;

    /**
     * A program manager already has two registered persons, one holding a "State" value of "KA" and one
     * with no custom fields, when it creates a new TEXT custom field "pan". Only the "pan" definition is
     * stored; neither person receives a "pan" key or any default value and both person rows stay exactly as
     * they were. This is the lazy behaviour the spec requires: a new field is absent on existing persons
     * until a value is set for them.
     */
    @Test
    void create_withNewFieldPan_storesOnlyTheDefinitionAndLeavesExistingPersonsUntouched() {
        // a PM with an existing "State" field and two persons registered before "pan" exists
        String pm = uid("pm");
        seedPmField(jdbc, pm, "State", "TEXT");
        String withState = seedPerson(jdbc, pm, fields("State", "KA"), Map.of());
        String withoutFields = seedPerson(jdbc, pm);
        var personsBefore = personRows(jdbc, pm);

        // the program manager is active
        ProgramManagerCustomFieldApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // create the TEXT field "pan"
        service.create(createFieldCommand(pm, "pan", "TEXT", false, false, "Permanent account number"));

        // the "pan" definition is stored with the command's fields, next to the existing "State"
        JsonNode definition = pmField(jdbc, pm, "pan").orElseThrow();
        assertThat(definition.path("programManagerId").path("id").asText()).isEqualTo(pm);
        assertThat(definition.path("customFieldId").path("id").asText()).isEqualTo("pan");
        assertThat(definition.path("dataType").asText()).isEqualTo("TEXT");
        assertThat(definition.path("name").asText()).isEqualTo("pan-name");
        assertThat(definition.path("description").asText()).isEqualTo("Permanent account number");
        assertThat(definition.path("isSearchable").asBoolean()).isFalse();
        assertThat(definition.path("isUnique").asBoolean()).isFalse();
        assertThat(definition.path("searchScope").asText()).isEqualTo("NA");
        assertThat(definition.path("mappedSearchKey").asText()).isEqualTo("NA");
        assertThat(pmFieldCount(jdbc, pm)).isEqualTo(2);

        // no existing person holds "pan"; both rows (person JSON, search keys, every column) are unchanged
        assertThat(personCustomFields(jdbc, pm, withState).has("pan")).isFalse();
        assertThat(personCustomFields(jdbc, pm, withoutFields).has("pan")).isFalse();
        assertThat(personRows(jdbc, pm)).isEqualTo(personsBefore);

        // the program-manager check was sent once
        RestProgramManagerServiceStubs.verifyIsActiveCalled(mockServerClient, pm, 1);
    }

    /**
     * A program manager already uses search keys SK1 to SK7 for seven searchable fields, and creates the
     * TEXT field "pan" as unique and searchable with scope PROGRAM_MANAGER. The definition is stored with
     * both flags set and is mapped to SK8, the only free search key, while the seven existing definitions
     * stay byte-for-byte unchanged. This is the spec'd "unique and searchable PM field" scenario: the field
     * is saved and gets a search key, which is what makes its uniqueness checkable.
     */
    @Test
    void create_uniqueSearchableTextWithSk1ToSk7Taken_isStoredAndMappedToSk8() {
        // seven searchable definitions already hold SK1..SK7 for this PM
        String pm = uid("pm");
        seedSearchablePmFieldsOn(jdbc, pm, "SK1", "SK2", "SK3", "SK4", "SK5", "SK6", "SK7");
        var definitionsBefore = pmFieldRows(jdbc, pm);

        // the program manager is active
        ProgramManagerCustomFieldApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // create pan as unique and searchable
        service.create(createFieldCommand(pm, "pan", "TEXT", true, true, "Permanent account number"));

        // pan is stored with both flags, PROGRAM_MANAGER scope and the one free search key SK8
        JsonNode definition = pmField(jdbc, pm, "pan").orElseThrow();
        assertThat(definition.path("programManagerId").path("id").asText()).isEqualTo(pm);
        assertThat(definition.path("customFieldId").path("id").asText()).isEqualTo("pan");
        assertThat(definition.path("dataType").asText()).isEqualTo("TEXT");
        assertThat(definition.path("name").asText()).isEqualTo("pan-name");
        assertThat(definition.path("description").asText()).isEqualTo("Permanent account number");
        assertThat(definition.path("isSearchable").asBoolean()).isTrue();
        assertThat(definition.path("isUnique").asBoolean()).isTrue();
        assertThat(definition.path("searchScope").asText()).isEqualTo("PROGRAM_MANAGER");
        assertThat(definition.path("mappedSearchKey").asText()).isEqualTo("SK8");

        // the seven existing definitions are untouched and pan is the only addition
        var definitionsAfter = pmFieldRows(jdbc, pm);
        assertThat(definitionsAfter).hasSize(8).containsAllEntriesOf(definitionsBefore);

        // the program-manager check was sent once
        RestProgramManagerServiceStubs.verifyIsActiveCalled(mockServerClient, pm, 1);
    }

    /**
     * A program manager with no fields yet creates the TEXT field "nickname" as searchable but not unique.
     * The definition is stored as searchable and not unique and is mapped to one of SK1 to SK8. The spec
     * says searchable stays optional when a field is not unique, and that a search key is assigned exactly
     * when the field is searchable.
     */
    @Test
    void create_searchableNotUniqueText_isStoredWithASearchKey() {
        // the program manager is active and has no definitions yet
        String pm = uid("pm");
        ProgramManagerCustomFieldApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // create nickname as searchable, not unique
        service.create(createFieldCommand(pm, "nickname", "TEXT", true, false, "Preferred name"));

        // stored as searchable, not unique, with some real search key (never NA)
        JsonNode definition = pmField(jdbc, pm, "nickname").orElseThrow();
        assertThat(definition.path("dataType").asText()).isEqualTo("TEXT");
        assertThat(definition.path("description").asText()).isEqualTo("Preferred name");
        assertThat(definition.path("isSearchable").asBoolean()).isTrue();
        assertThat(definition.path("isUnique").asBoolean()).isFalse();
        assertThat(definition.path("searchScope").asText()).isEqualTo("PROGRAM_MANAGER");
        assertThat(definition.path("mappedSearchKey").asText()).matches("SK[1-8]");
        assertThat(pmFieldCount(jdbc, pm)).isEqualTo(1);

        // the program-manager check was sent once
        RestProgramManagerServiceStubs.verifyIsActiveCalled(mockServerClient, pm, 1);
    }

    /**
     * A program manager creates the LIST field "narration" as neither unique nor searchable. The definition
     * is stored as a LIST with scope NA and search key NA. The spec keeps this combination valid: only a
     * unique LIST is rejected, so a plain list field must still be accepted.
     */
    @Test
    void create_nonUniqueNonSearchableList_isStoredWithoutASearchKey() {
        // the program manager is active
        String pm = uid("pm");
        ProgramManagerCustomFieldApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // create narration as a plain LIST field
        service.create(createFieldCommand(pm, "narration", "LIST", false, false, "Reason for the transaction"));

        // stored as LIST, not searchable, not unique, with NA scope and NA search key
        JsonNode definition = pmField(jdbc, pm, "narration").orElseThrow();
        assertThat(definition.path("customFieldId").path("id").asText()).isEqualTo("narration");
        assertThat(definition.path("dataType").asText()).isEqualTo("LIST");
        assertThat(definition.path("name").asText()).isEqualTo("narration-name");
        assertThat(definition.path("description").asText()).isEqualTo("Reason for the transaction");
        assertThat(definition.path("isSearchable").asBoolean()).isFalse();
        assertThat(definition.path("isUnique").asBoolean()).isFalse();
        assertThat(definition.path("searchScope").asText()).isEqualTo("NA");
        assertThat(definition.path("mappedSearchKey").asText()).isEqualTo("NA");
        assertThat(pmFieldCount(jdbc, pm)).isEqualTo(1);

        // the program-manager check was sent once
        RestProgramManagerServiceStubs.verifyIsActiveCalled(mockServerClient, pm, 1);
    }
}
