package com.integra.customermgmt.integration.personApplicationServices.updateCustomField.database;

import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.changeCustomFieldCommand;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.fields;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.outboxEventTypes;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.personRow;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.seedPerson;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.seedPmField;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.uid;
import static com.integra.customermgmt.integration.support.IntegrationTestSchema.FORCE_OUTBOX_FAILURE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.integra.common.infrastrure.exception.customException.JDBCQueryExecutionException;
import com.integra.customermgmt.application.KYC.Person.PersonApplicationServices;
import com.integra.customermgmt.integration.support.AbstractIntegrationTest;
import com.integra.customermgmt.integration.support.PersonApplicationServicesStubs;

class PersonApplicationServicesUpdateCustomFieldAtomicityIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private PersonApplicationServices service;

    /**
     * The person holds "State" = "KA" and the update sets it to a new value whose CustomFieldChanged event
     * cannot be written to the outbox (the last step of the method fails after the person was saved). The
     * failure propagates and, after the surrounding transaction rolls back, the person row is exactly as
     * before and no event exists, so a value change is never stored without its event or the reverse.
     */
    @Test
    void updateCustomField_whenRecordingTheEventFails_rollsBackThePersonSaveAndRecordsNoEvent() {
        // the person holds State = KA
        String pm = uid("pm");
        seedPmField(jdbc, pm, "State", "TEXT");
        String person = seedPerson(jdbc, pm, fields("State", "KA"), Map.of());
        var before = personRow(jdbc, pm, person);
        PersonApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // the new value carries the marker that makes the outbox insert (after the person save) fail
        String failingValue = "MH-" + FORCE_OUTBOX_FAILURE;

        // the whole call runs in one transaction and fails at the event step
        assertThatThrownBy(() -> inTransaction(() ->
                service.updateCustomField(changeCustomFieldCommand(pm, person, "State", failingValue))))
                .isInstanceOf(JDBCQueryExecutionException.class)
                .hasMessageContaining("forced outbox failure");

        // the person save was rolled back with it and no event exists
        assertThat(personRow(jdbc, pm, person)).isEqualTo(before);
        assertThat(outboxEventTypes(jdbc, pm)).isEmpty();
    }
}
