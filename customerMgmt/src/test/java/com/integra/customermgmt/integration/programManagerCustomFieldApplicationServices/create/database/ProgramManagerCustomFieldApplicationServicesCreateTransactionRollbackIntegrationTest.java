package com.integra.customermgmt.integration.programManagerCustomFieldApplicationServices.create.database;

import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.createFieldCommand;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.outboxEventTypes;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.pmField;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.uid;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.integra.customermgmt.application.KYC.CustomField.ProgramManager.ProgramManagerCustomFieldApplicationServices;
import com.integra.customermgmt.integration.support.AbstractIntegrationTest;
import com.integra.customermgmt.integration.support.ProgramManagerCustomFieldApplicationServicesStubs;

class ProgramManagerCustomFieldApplicationServicesCreateTransactionRollbackIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private ProgramManagerCustomFieldApplicationServices service;

    /**
     * Inside one transaction the program manager creates "pan" and the caller then fails. The definition row
     * is visible inside the transaction, proving it was written; after the rollback it is gone and no event
     * remains, so creation joins the caller's transaction instead of committing on its own.
     */
    @Test
    void create_whenCallerFailsAfterTheWrite_definitionRowIsRolledBack() {
        // the PM is active
        String pm = uid("pm");
        ProgramManagerCustomFieldApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // creation succeeds inside the transaction, the row is visible there, then the caller fails
        assertThatThrownBy(() -> inTransaction(() -> {
            service.create(createFieldCommand(pm, "pan", "TEXT", false, false, "Permanent account number"));
            Integer inTx = applicationJdbc().queryForObject(
                    "SELECT count(*) FROM \"programManagerCustomFieldRepository\" WHERE program_mngr_id = ? AND custom_field_id = 'pan'",
                    Integer.class, pm);
            assertThat(inTx).isEqualTo(1);
            throw new IllegalStateException("caller failed after the create");
        })).isInstanceOf(IllegalStateException.class).hasMessage("caller failed after the create");

        // the definition and its event are gone
        assertThat(pmField(jdbc, pm, "pan")).isEmpty();
        assertThat(outboxEventTypes(jdbc, pm)).isEmpty();
    }
}
