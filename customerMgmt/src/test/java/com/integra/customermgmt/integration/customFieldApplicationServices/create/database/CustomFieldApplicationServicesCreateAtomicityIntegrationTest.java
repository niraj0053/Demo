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

class CustomFieldApplicationServicesCreateAtomicityIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private CustomFieldApplicationServices service;

    @Autowired
    private CustomFieldRepository repository;

    /**
     * A global field "pan" is created next to a pre-existing field. The definition is saved and the last
     * step (recording the event in the outbox) then fails. The failure propagates and, after the transaction
     * rolls back, no "pan" row and no event exist while the pre-existing row is unchanged, so creation is
     * all or nothing.
     */
    @Test
    void create_whenRecordingTheEventFails_rollsBackTheDefinition() {
        // a pre-existing field, captured
        String prefix = uid("cfa");
        seedGlobalField(jdbc, prefix + "-old", "TEXT");
        var before = globalFieldRows(jdbc, prefix);

        // the description carries the marker that makes the outbox insert fail after the save
        assertThatThrownBy(() -> inTransaction(() -> service.create(
                createGlobalFieldCommand(prefix + "-new", "TEXT", false, false, "NA", "pan " + FORCE_OUTBOX_FAILURE))))
                .isInstanceOf(JDBCQueryExecutionException.class)
                .hasMessageContaining("forced outbox failure");

        // nothing of the creation remains
        assertThat(globalField(jdbc, prefix + "-new")).isEmpty();
        assertThat(outboxEventTypes(jdbc, prefix + "-new")).isEmpty();
        assertThat(globalFieldRows(jdbc, prefix)).isEqualTo(before);
    }
}
