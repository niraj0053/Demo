package com.integra.customermgmt.integration.personApplicationServices.updateCustomFields.database;

import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.CUSTOM_FIELD_CHANGED_TYPE;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.changeCustomFieldsCommand;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.fields;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.outboxEventTypes;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.personCustomFields;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.personRow;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.seedPerson;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.seedPmField;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.uid;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.CannotCreateTransactionException;

import com.integra.customermgmt.application.KYC.Person.PersonApplicationServices;
import com.integra.customermgmt.integration.support.AbstractIntegrationTest;
import com.integra.customermgmt.integration.support.PersonApplicationServicesStubs;

class PersonApplicationServicesUpdateCustomFieldsConnectionResetIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private PersonApplicationServices service;

    /**
     * The database connection is cut while "pan" and "city" are being set on a person, so the request fails
     * with a data-access error and neither value nor any event is stored. Once the connection is restored the
     * same request succeeds and stores both values, showing the pool recovers after a reset.
     */
    @Test
    void updateCustomFields_whenDatabaseConnectionIsCut_failsWithoutWritingAndSucceedsAfterRecovery() throws Exception {
        // pan and city are defined; the person holds neither
        String pm = uid("pm");
        seedPmField(jdbc, pm, "pan", "TEXT");
        seedPmField(jdbc, pm, "city", "TEXT");
        String person = seedPerson(jdbc, pm);
        var before = personRow(jdbc, pm, person);
        PersonApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // every connection through the proxy is reset
        cutDatabaseConnection();

        // the request fails and nothing is written
        Throwable failure = assertTimeoutPreemptively(HUNG_TEST_GUARD, () -> catchThrowable(() ->
                service.updateCustomFields(changeCustomFieldsCommand(pm, person, fields("pan", "ABCDE1234F", "city", "Mysuru")))));
        assertThat(failure).isInstanceOf(CannotCreateTransactionException.class);
        assertThat(personRow(jdbc, pm, person)).isEqualTo(before);
        assertThat(outboxEventTypes(jdbc, pm)).isEmpty();

        // after the connection is restored the same request succeeds
        healDatabaseConnection();
        service.updateCustomFields(changeCustomFieldsCommand(pm, person, fields("pan", "ABCDE1234F", "city", "Mysuru")));
        assertThat(personCustomFields(jdbc, pm, person).path("pan").asText()).isEqualTo("ABCDE1234F");
        assertThat(personCustomFields(jdbc, pm, person).path("city").asText()).isEqualTo("Mysuru");
        assertThat(outboxEventTypes(jdbc, pm)).containsOnly(CUSTOM_FIELD_CHANGED_TYPE).hasSize(2);
    }
}
