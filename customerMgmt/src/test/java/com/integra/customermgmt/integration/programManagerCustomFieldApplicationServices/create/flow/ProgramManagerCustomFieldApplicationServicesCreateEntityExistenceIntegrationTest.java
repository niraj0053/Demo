package com.integra.customermgmt.integration.programManagerCustomFieldApplicationServices.create.flow;

import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.createFieldCommand;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.pmField;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.pmFieldCount;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.seedPmField;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.uid;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;

import com.integra.customermgmt.application.KYC.CustomField.ProgramManager.ProgramManagerCustomFieldApplicationServices;
import com.integra.customermgmt.domain.model.KYC.CustomFields.CustomFieldId;
import com.integra.customermgmt.domain.model.KYC.CustomFields.ProgramManager.ProgramManagerCustomField;
import com.integra.customermgmt.domain.model.KYC.CustomFields.ProgramManager.ProgramManagerCustomFieldRepository;
import com.integra.customermgmt.domain.model.ProgramManagerId;
import com.integra.customermgmt.integration.support.AbstractIntegrationTest;
import com.integra.customermgmt.integration.support.ProgramManagerCustomFieldApplicationServicesStubs;

class ProgramManagerCustomFieldApplicationServicesCreateEntityExistenceIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private ProgramManagerCustomFieldApplicationServices service;

    @Autowired
    private ProgramManagerCustomFieldRepository repository;

    // ─── ProgramManagerCustomField ───

    /**
     * After the program manager creates the TEXT field "pan", the definition exists for the pair (PM, "pan"),
     * loads with the command's data type, name and flags, and is listed among the PM's definitions. This is
     * the lookup the person custom-field update now uses to decide whether a field is defined.
     */
    @Test
    void create_afterCreatingPan_definitionExistsAndLoadsForThatProgramManager() {
        // the PM is active
        String pm = uid("pm");
        ProgramManagerCustomFieldApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // create pan
        service.create(createFieldCommand(pm, "pan", "TEXT", false, false, "Permanent account number"));

        // the (PM, pan) definition exists
        assertThat(repository.existsByIdAndProgramManagerId(new CustomFieldId("pan"), new ProgramManagerId(pm))).isTrue();

        // it loads with the command's fields
        ProgramManagerCustomField loaded = repository.findByIdAndProgramManagerId(new CustomFieldId("pan"), new ProgramManagerId(pm));
        assertThat(loaded.programManagerId().id()).isEqualTo(pm);
        assertThat(loaded.customFieldId().id()).isEqualTo("pan");
        assertThat(loaded.dataType()).isEqualTo(ProgramManagerCustomField.DataType.TEXT);
        assertThat(loaded.name()).isEqualTo("pan-name");
        assertThat(loaded.isSearchable()).isFalse();
        assertThat(loaded.isUnique()).isFalse();

        // it is listed among the PM's definitions
        assertThat(repository.findByProgramManagerId(new ProgramManagerId(pm)))
                .extracting(f -> f.customFieldId().id()).containsExactly("pan");
    }

    /**
     * After "pan" is created for one program manager, the existence check answers false for an unknown field
     * id of that PM and for "pan" under a different PM, instead of throwing. Field definitions are scoped to
     * their program manager, which is why a field defined for another PM is rejected on update.
     */
    @Test
    void create_existenceCheck_isFalseForUnknownFieldAndForAnotherProgramManager() {
        // pan is created for one PM
        String pm = uid("pm");
        ProgramManagerCustomFieldApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);
        service.create(createFieldCommand(pm, "pan", "TEXT", false, false, "Permanent account number"));

        // an unknown field of this PM and pan of another PM do not exist
        assertThat(repository.existsByIdAndProgramManagerId(new CustomFieldId("ghost"), new ProgramManagerId(pm))).isFalse();
        assertThat(repository.existsByIdAndProgramManagerId(new CustomFieldId("pan"), new ProgramManagerId(uid("other-pm")))).isFalse();
    }

    /**
     * The program manager already has a stored TEXT definition "pan" (not searchable, not unique, with the
     * seeded description), and a second create for the same (PM, "pan") pair arrives as a searchable LIST
     * with a new description. The second create is rejected with CUSTOM_FIELD_ALREADY_EXISTS before the
     * repository's upsert can run, so the original row is unchanged in every field and the PM still has one
     * definition. Without this check the save would silently overwrite the existing definition.
     */
    @Test
    void create_withDuplicatePmAndFieldId_isRejectedAndTheOriginalRowIsUnaffected() {
        // an existing pan definition for this PM, captured as stored
        String pm = uid("pm");
        seedPmField(jdbc, pm, "pan", "TEXT");
        var original = pmField(jdbc, pm, "pan").orElseThrow();
        ProgramManagerCustomFieldApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // a second create for (PM, pan) with different attributes is rejected as a duplicate
        assertThatThrownBy(() -> service.create(
                createFieldCommand(pm, "pan", "TEXT", true, false, "Overwritten description")))
                .isInstanceOf(DuplicateKeyException.class)
                .hasMessage("CUSTOM_FIELD_ALREADY_EXISTS");

        // the original definition is unchanged field by field and is still the only one
        var after = pmField(jdbc, pm, "pan").orElseThrow();
        assertThat(after).isEqualTo(original);
        assertThat(after.path("description").asText()).isEqualTo("pan-description");
        assertThat(after.path("isSearchable").asBoolean()).isFalse();
        assertThat(after.path("mappedSearchKey").asText()).isEqualTo("NA");
        assertThat(pmFieldCount(jdbc, pm)).isEqualTo(1);
    }

    /**
     * "pan" is already defined for one program manager, and a second program manager creates its own
     * "pan". The key of a definition is the pair (program manager, field id), so the second create is
     * accepted, both definitions exist side by side, and the first one is not modified.
     */
    @Test
    void create_sameFieldIdForAnotherProgramManager_isAcceptedAndTheFirstDefinitionIsUntouched() {
        // pan already exists for the first PM; the second PM is active
        String firstPm = uid("pm");
        String secondPm = uid("pm");
        seedPmField(jdbc, firstPm, "pan", "TEXT");
        var firstBefore = pmField(jdbc, firstPm, "pan").orElseThrow();
        ProgramManagerCustomFieldApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, secondPm);

        // the second PM creates its own pan
        service.create(createFieldCommand(secondPm, "pan", "TEXT", false, false, "Permanent account number"));

        // both definitions exist and the first is unchanged
        assertThat(repository.existsByIdAndProgramManagerId(new CustomFieldId("pan"), new ProgramManagerId(secondPm))).isTrue();
        assertThat(repository.existsByIdAndProgramManagerId(new CustomFieldId("pan"), new ProgramManagerId(firstPm))).isTrue();
        assertThat(pmField(jdbc, firstPm, "pan")).contains(firstBefore);
        assertThat(pmField(jdbc, secondPm, "pan").orElseThrow().path("description").asText())
                .isEqualTo("Permanent account number");
    }
}
