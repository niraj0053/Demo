package com.integra.customermgmt.integration.customFieldApplicationServices.create.database;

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

class CustomFieldApplicationServicesCreateTransactionRollbackIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private CustomFieldApplicationServices service;

    @Autowired
    private CustomFieldRepository repository;

    /**
     * Inside one transaction "pan" is created and the caller then fails. The row is visible inside the
     * transaction, proving it was written; after the rollback it and its event are gone, so creation joins
     * the caller's transaction instead of committing on its own.
     */
    @Test
    void create_whenCallerFailsAfterTheWrite_definitionRowIsRolledBack() {
        // unique id
        String id = uid("cf");

        // create inside the transaction, see the row there, then fail
        assertThatThrownBy(() -> inTransaction(() -> {
            service.create(createGlobalFieldCommand(id, "TEXT", false, false, "NA", "Permanent account number"));
            Integer inTx = applicationJdbc().queryForObject(
                    "SELECT count(*) FROM \"customFieldRepository\" WHERE custom_field_id = ?", Integer.class, id);
            assertThat(inTx).isEqualTo(1);
            throw new IllegalStateException("caller failed after the create");
        })).isInstanceOf(IllegalStateException.class).hasMessage("caller failed after the create");

        // row and event are gone
        assertThat(globalField(jdbc, id)).isEmpty();
        assertThat(outboxEventTypes(jdbc, id)).isEmpty();
    }
}
