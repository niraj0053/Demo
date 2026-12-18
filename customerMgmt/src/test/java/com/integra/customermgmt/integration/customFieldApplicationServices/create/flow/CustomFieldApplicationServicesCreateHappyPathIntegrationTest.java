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

class CustomFieldApplicationServicesCreateHappyPathIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private CustomFieldApplicationServices service;

    @Autowired
    private CustomFieldRepository repository;

    /**
     * A new global field "pan" is created as a plain TEXT field that is neither searchable nor unique, with
     * search scope NA. Afterwards exactly one definition row exists whose stored JSON carries every command
     * value, so creating a field persists precisely what the caller asked for. No upstream is involved, so
     * MockServer is not used.
     */
    @Test
    void create_plainTextField_storesDefinitionWithEveryCommandValue() {
        // a unique id so the test does not collide with any other global field
        String id = uid("cf");

        // create the plain TEXT field
        service.create(createGlobalFieldCommand(id, "TEXT", false, false, "NA", "Permanent account number"));

        // the stored definition holds each value of the command
        JsonNode stored = globalField(jdbc, id).orElseThrow();
        assertThat(stored.path("customFieldId").path("id").asText()).isEqualTo(id);
        assertThat(stored.path("dataType").asText()).isEqualTo("TEXT");
        assertThat(stored.path("name").asText()).isEqualTo(id + "-name");
        assertThat(stored.path("description").asText()).isEqualTo("Permanent account number");
        assertThat(stored.path("isSearchable").asBoolean()).isFalse();
        assertThat(stored.path("isUnique").asBoolean()).isFalse();
        assertThat(stored.path("searchScope").asText()).isEqualTo("NA");
    }

    /**
     * A global field is created as a unique and searchable TEXT field with scope GLOBAL, which the
     * unique-requires-searchable rule allows. The stored row keeps both flags true and the GLOBAL scope.
     */
    @Test
    void create_uniqueSearchableTextField_isSaved() {
        // unique id
        String id = uid("cf");

        // create the unique, searchable field
        service.create(createGlobalFieldCommand(id, "TEXT", true, true, "GLOBAL", "Passport number"));

        // both flags and the scope are stored
        JsonNode stored = globalField(jdbc, id).orElseThrow();
        assertThat(stored.path("isSearchable").asBoolean()).isTrue();
        assertThat(stored.path("isUnique").asBoolean()).isTrue();
        assertThat(stored.path("searchScope").asText()).isEqualTo("GLOBAL");
    }

    /**
     * A lower-case data type "list" with scope NA is created as a non-searchable, non-unique field. The data
     * type check is case-insensitive and the definition is stored as LIST, so callers need not normalise the
     * type themselves.
     */
    @Test
    void create_lowerCaseListType_isAcceptedAndStoredAsList() {
        // unique id
        String id = uid("cf");

        // create with a lower-case data type
        service.create(createGlobalFieldCommand(id, "list", false, false, "NA", "Allowed states"));

        // stored as LIST
        assertThat(globalField(jdbc, id).orElseThrow().path("dataType").asText()).isEqualTo("LIST");
    }

    /**
     * Two different global fields are created one after the other, and a third untouched field is seeded
     * beforehand. Both new rows exist and the seeded row is byte-for-byte unchanged.
     */
    @Test
    void create_twoFields_leavesPreExistingFieldUntouched() {
        // a pre-existing field sharing a prefix with the new ones
        String prefix = uid("cfh");
        seedGlobalField(jdbc, prefix + "-old", "TEXT");
        String oldBefore = globalFieldRows(jdbc, prefix).get(prefix + "-old");

        // create two new fields
        service.create(createGlobalFieldCommand(prefix + "-a", "TEXT", false, false, "NA", "first"));
        service.create(createGlobalFieldCommand(prefix + "-b", "TEXT", false, false, "NA", "second"));

        // three rows now, the old one unchanged
        var rows = globalFieldRows(jdbc, prefix);
        assertThat(rows).containsOnlyKeys(prefix + "-old", prefix + "-a", prefix + "-b");
        assertThat(rows.get(prefix + "-old")).isEqualTo(oldBefore);
    }
}
