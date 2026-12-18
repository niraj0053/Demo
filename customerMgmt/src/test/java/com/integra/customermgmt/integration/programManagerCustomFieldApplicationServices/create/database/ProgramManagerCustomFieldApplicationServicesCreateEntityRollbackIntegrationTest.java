package com.integra.customermgmt.integration.programManagerCustomFieldApplicationServices.create.database;

import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.createFieldCommand;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.pmField;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.pmFieldCount;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.seedPmField;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.uid;
import static com.integra.customermgmt.integration.support.IntegrationTestSchema.FORCE_OUTBOX_FAILURE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.integra.common.infrastrure.exception.customException.JDBCQueryExecutionException;
import com.integra.customermgmt.application.KYC.CustomField.ProgramManager.ProgramManagerCustomFieldApplicationServices;
import com.integra.customermgmt.domain.model.KYC.CustomFields.CustomFieldId;
import com.integra.customermgmt.domain.model.KYC.CustomFields.ProgramManager.ProgramManagerCustomFieldRepository;
import com.integra.customermgmt.domain.model.ProgramManagerId;
import com.integra.customermgmt.integration.support.AbstractIntegrationTest;
import com.integra.customermgmt.integration.support.ProgramManagerCustomFieldApplicationServicesStubs;

class ProgramManagerCustomFieldApplicationServicesCreateEntityRollbackIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private ProgramManagerCustomFieldApplicationServices service;

    @Autowired
    private ProgramManagerCustomFieldRepository repository;

    // ─── ProgramManagerCustomField ───

    /**
     * The program manager already has a "State" definition, captured before the call. Creating "pan" writes
     * its definition and then fails at the event step. After the rollback the created "pan" definition does
     * not exist (by the repository existence check and by its natural key), and the pre-existing "State"
     * definition is unchanged, so a failed creation leaves the PM's field set as it was.
     */
    @Test
    void create_whenFailingAfterTheDefinitionIsWritten_createdDefinitionDoesNotExistAndExistingOnesAreUnchanged() {
        // an existing State definition, captured
        String pm = uid("pm");
        seedPmField(jdbc, pm, "State", "TEXT");
        var stateBefore = pmField(jdbc, pm, "State").orElseThrow();
        ProgramManagerCustomFieldApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // the pan definition is saved, then the outbox insert fails on the marker
        assertThatThrownBy(() -> inTransaction(() ->
                service.create(createFieldCommand(pm, "pan", "TEXT", false, false, "pan " + FORCE_OUTBOX_FAILURE))))
                .isInstanceOf(JDBCQueryExecutionException.class);

        // the created definition does not exist
        assertThat(repository.existsByIdAndProgramManagerId(new CustomFieldId("pan"), new ProgramManagerId(pm))).isFalse();
        assertThat(pmField(jdbc, pm, "pan")).isEmpty();

        // the existing definition is unchanged and the PM still has exactly one
        assertThat(pmField(jdbc, pm, "State")).contains(stateBefore);
        assertThat(pmFieldCount(jdbc, pm)).isEqualTo(1);
    }
}
