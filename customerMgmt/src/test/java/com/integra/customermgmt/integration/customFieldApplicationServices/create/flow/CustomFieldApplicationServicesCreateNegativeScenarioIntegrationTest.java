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

class CustomFieldApplicationServicesCreateNegativeScenarioIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private CustomFieldApplicationServices service;

    @Autowired
    private CustomFieldRepository repository;

    /**
     * A global field is created as unique but not searchable. The domain rule rejects it with
     * UNIQUE_FIELD_MUST_BE_SEARCHABLE, and neither a definition nor an event is saved.
     */
    @Test
    void create_uniqueNotSearchable_isRejectedAndNothingSaved() {
        // unique id
        String id = uid("cf");

        // rejected with the spec'd code
        assertThatThrownBy(() -> service.create(createGlobalFieldCommand(id, "TEXT", false, true, "NA", "pan")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage(DefinedErrorCodes.ErrorCodes.UNIQUE_FIELD_MUST_BE_SEARCHABLE.toString());

        // nothing saved
        assertThat(globalField(jdbc, id)).isEmpty();
        assertThat(outboxEventTypes(jdbc, id)).isEmpty();
    }

    /**
     * A global LIST field is created as unique. A LIST can never be searchable, so it is rejected up front
     * with LIST_CUSTOM_FIELD_CAN_NOT_BE_UNIQUE rather than the searchable error, and nothing is saved.
     */
    @Test
    void create_uniqueList_isRejectedWithListCodeAndNothingSaved() {
        // unique id
        String id = uid("cf");

        // rejected with the LIST code
        assertThatThrownBy(() -> service.create(createGlobalFieldCommand(id, "LIST", false, true, "NA", "states")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage(DefinedErrorCodes.ErrorCodes.LIST_CUSTOM_FIELD_CAN_NOT_BE_UNIQUE.toString());

        // nothing saved
        assertThat(globalField(jdbc, id)).isEmpty();
        assertThat(outboxEventTypes(jdbc, id)).isEmpty();
    }

    /**
     * A global field is created with data type "NUMBER", which is neither TEXT nor LIST. It is rejected with
     * INVALID_CUSTOM_FIELD_DATA_TYPE and nothing is saved.
     */
    @Test
    void create_unknownDataType_isRejectedAndNothingSaved() {
        // unique id
        String id = uid("cf");

        // rejected with the data-type code
        assertThatThrownBy(() -> service.create(createGlobalFieldCommand(id, "NUMBER", false, false, "NA", "age")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage(DefinedErrorCodes.ErrorCodes.INVALID_CUSTOM_FIELD_DATA_TYPE.toString());

        // nothing saved
        assertThat(globalField(jdbc, id)).isEmpty();
        assertThat(outboxEventTypes(jdbc, id)).isEmpty();
    }

    /**
     * A searchable field is created with search scope NA, which is only valid for non-searchable fields. It is
     * rejected with INVALID_SEARCH_SCOPE and nothing is saved.
     */
    @Test
    void create_searchableWithScopeNa_isRejectedAndNothingSaved() {
        // unique id
        String id = uid("cf");

        // rejected with the scope code
        assertThatThrownBy(() -> service.create(createGlobalFieldCommand(id, "TEXT", true, false, "NA", "pan")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage(DefinedErrorCodes.ErrorCodes.INVALID_SEARCH_SCOPE.toString());

        // nothing saved
        assertThat(globalField(jdbc, id)).isEmpty();
        assertThat(outboxEventTypes(jdbc, id)).isEmpty();
    }

    /**
     * A LIST field is created as searchable with scope GLOBAL. A LIST cannot be searchable, so it is rejected
     * with INVALID_SEARCHABLE_FLAG_FOR_LIST_DATA_TYPE and nothing is saved.
     */
    @Test
    void create_searchableList_isRejectedAndNothingSaved() {
        // unique id
        String id = uid("cf");

        // rejected with the list-searchable code
        assertThatThrownBy(() -> service.create(createGlobalFieldCommand(id, "LIST", true, false, "GLOBAL", "states")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(DefinedErrorCodes.ErrorCodes.INVALID_SEARCHABLE_FLAG_FOR_LIST_DATA_TYPE.toString());

        // nothing saved
        assertThat(globalField(jdbc, id)).isEmpty();
        assertThat(outboxEventTypes(jdbc, id)).isEmpty();
    }
}
