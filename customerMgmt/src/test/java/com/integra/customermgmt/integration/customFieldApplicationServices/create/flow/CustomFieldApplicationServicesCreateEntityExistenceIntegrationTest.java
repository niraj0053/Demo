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

class CustomFieldApplicationServicesCreateEntityExistenceIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private CustomFieldApplicationServices service;

    @Autowired
    private CustomFieldRepository repository;

    // ─── CustomField ───

    /**
     * After "pan" is created the repository existence check is true, the definition loads with the created
     * values, and the isExists service method agrees. A different unknown id is reported as absent, so
     * existence checks reflect exactly what was created.
     */
    @Test
    void create_afterCreating_definitionExistsAndUnknownIdDoesNot() {
        // unique ids for the created and an unknown field
        String id = uid("cf");
        String unknown = uid("cf-unknown");

        // create the field
        service.create(createGlobalFieldCommand(id, "TEXT", false, false, "NA", "desc"));

        // the created one is found by every route
        assertThat(repository.existsById(new CustomFieldId(id))).isTrue();
        assertThat(service.isExists(id)).isTrue();
        assertThat(repository.findById(new CustomFieldId(id)).name()).isEqualTo(id + "-name");

        // the unknown one is not
        assertThat(repository.existsById(new CustomFieldId(unknown))).isFalse();
        assertThat(service.isExists(unknown)).isFalse();
        assertThat(globalField(jdbc, unknown)).isEmpty();
    }

    /**
     * "pan" already exists with description "original". Creating the same id again is rejected with
     * CUSTOM_FIELD_ALREADY_EXISTS and the stored original row is exactly as it was, so a duplicate can
     * never overwrite a definition (the repository save would otherwise upsert).
     */
    @Test
    void create_withDuplicateId_isRejectedAndOriginalRowIsUnaffected() {
        // an existing definition, captured
        String id = uid("cf");
        seedGlobalField(jdbc, id, "TEXT");
        String before = globalFieldRows(jdbc, id).get(id);

        // the duplicate is rejected with a different description and flags
        assertThatThrownBy(() -> service.create(createGlobalFieldCommand(id, "TEXT", true, false, "GLOBAL", "changed")))
                .isInstanceOf(DuplicateKeyException.class)
                .hasMessage(DefinedErrorCodes.ErrorCodes.CUSTOM_FIELD_ALREADY_EXISTS.toString());

        // the original row is byte-for-byte unchanged and still the only one
        assertThat(globalFieldRows(jdbc, id)).hasSize(1);
        assertThat(globalFieldRows(jdbc, id).get(id)).isEqualTo(before);
    }
}
