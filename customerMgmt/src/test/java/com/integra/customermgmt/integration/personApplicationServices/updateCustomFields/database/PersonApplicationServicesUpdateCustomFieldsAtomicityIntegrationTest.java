package com.integra.customermgmt.integration.personApplicationServices.updateCustomFields.database;

import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.changeCustomFieldsCommand;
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

class PersonApplicationServicesUpdateCustomFieldsAtomicityIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private PersonApplicationServices service;

    /**
     * One request sets "pan" and "city"; the person is saved once with both values and the first event is
     * written, but the second entry's event cannot be written to the outbox. The failure propagates and,
     * after the surrounding transaction rolls back, the person row is exactly as before and neither event
     * exists, so a multiple-field update is stored completely with all its events or not at all.
     */
    @Test
    void updateCustomFields_whenRecordingTheSecondEventFails_rollsBackThePersonSaveAndTheFirstEvent() {
        // pan and city are defined; the person holds city = Bengaluru only
        String pm = uid("pm");
        seedPmField(jdbc, pm, "pan", "TEXT");
        seedPmField(jdbc, pm, "city", "TEXT");
        String person = seedPerson(jdbc, pm, fields("city", "Bengaluru"), Map.of());
        var before = personRow(jdbc, pm, person);
        PersonApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // the second entry's value carries the marker that makes its outbox insert fail
        assertThatThrownBy(() -> inTransaction(() -> service.updateCustomFields(changeCustomFieldsCommand(pm, person,
                fields("pan", "ABCDE1234F", "city", "Mysuru-" + FORCE_OUTBOX_FAILURE)))))
                .isInstanceOf(JDBCQueryExecutionException.class)
                .hasMessageContaining("forced outbox failure");

        // the person save and every event were rolled back together
        assertThat(personRow(jdbc, pm, person)).isEqualTo(before);
        assertThat(outboxEventTypes(jdbc, pm)).isEmpty();
    }
}
