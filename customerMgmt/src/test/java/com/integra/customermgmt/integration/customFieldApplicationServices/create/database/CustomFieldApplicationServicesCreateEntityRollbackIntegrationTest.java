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

class CustomFieldApplicationServicesCreateEntityRollbackIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private CustomFieldApplicationServices service;

    @Autowired
    private CustomFieldRepository repository;

    // ─── CustomField ───

    /**
     * A field "old" exists, captured before the call. Creating "new" writes its definition and then fails at
     * the event step. After the rollback "new" does not exist (repository check and row lookup) and "old" is
     * restored field by field, so a failed creation leaves the field set as it was.
     */
    @Test
    void create_whenFailingAfterTheDefinitionIsWritten_createdDefinitionDoesNotExistAndExistingOnesAreUnchanged() {
        // an existing definition, captured
        String prefix = uid("cfr");
        seedGlobalField(jdbc, prefix + "-old", "TEXT");
        var oldBefore = globalField(jdbc, prefix + "-old").orElseThrow();

        // the new definition is saved, then the outbox insert fails on the marker
        assertThatThrownBy(() -> inTransaction(() -> service.create(
                createGlobalFieldCommand(prefix + "-new", "TEXT", false, false, "NA", "new " + FORCE_OUTBOX_FAILURE))))
                .isInstanceOf(JDBCQueryExecutionException.class);

        // the created definition does not exist
        assertThat(repository.existsById(new CustomFieldId(prefix + "-new"))).isFalse();
        assertThat(globalField(jdbc, prefix + "-new")).isEmpty();

        // the existing definition is unchanged and still the only one
        assertThat(globalField(jdbc, prefix + "-old")).contains(oldBefore);
        assertThat(globalFieldRows(jdbc, prefix)).hasSize(1);
    }
}
