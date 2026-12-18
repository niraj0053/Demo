package com.integra.customermgmt.integration.programManagerCustomFieldApplicationServices.create.database;

import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.createFieldCommand;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.fields;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.outboxEventTypes;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.personRows;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.pmField;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.seedPerson;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.uid;
import static com.integra.customermgmt.integration.support.IntegrationTestSchema.FORCE_OUTBOX_FAILURE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.integra.common.infrastrure.exception.customException.JDBCQueryExecutionException;
import com.integra.customermgmt.application.KYC.CustomField.ProgramManager.ProgramManagerCustomFieldApplicationServices;
import com.integra.customermgmt.integration.support.AbstractIntegrationTest;
import com.integra.customermgmt.integration.support.ProgramManagerCustomFieldApplicationServicesStubs;

class ProgramManagerCustomFieldApplicationServicesCreateAtomicityIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private ProgramManagerCustomFieldApplicationServices service;

    /**
     * The program manager creates "pan", the definition is saved, and the method's last step (recording its
     * event in the outbox) then fails. The failure propagates and, after the surrounding transaction rolls
     * back, no "pan" definition exists, no event exists and the PM's existing person is untouched, so field
     * creation is all or nothing.
     */
    @Test
    void create_whenRecordingTheEventFails_rollsBackTheDefinitionAndLeavesPersonsUntouched() {
        // the PM has an existing person; the PM is active
        String pm = uid("pm");
        seedPerson(jdbc, pm, fields("State", "KA"), Map.of());
        var personsBefore = personRows(jdbc, pm);
        ProgramManagerCustomFieldApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // the description carries the marker that makes the outbox insert (after the definition save) fail
        assertThatThrownBy(() -> inTransaction(() ->
                service.create(createFieldCommand(pm, "pan", "TEXT", false, false, "pan " + FORCE_OUTBOX_FAILURE))))
                .isInstanceOf(JDBCQueryExecutionException.class)
                .hasMessageContaining("forced outbox failure");

        // nothing of the creation remains and the person is untouched
        assertThat(pmField(jdbc, pm, "pan")).isEmpty();
        assertThat(outboxEventTypes(jdbc, pm)).isEmpty();
        assertThat(personRows(jdbc, pm)).isEqualTo(personsBefore);
    }
}
