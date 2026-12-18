package com.integra.customermgmt.integration.personApplicationServices.updateCustomField.database;

import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.changeCustomFieldCommand;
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
import com.integra.customermgmt.integration.support.IntegrationTestFixtures;
import com.integra.customermgmt.integration.support.PersonApplicationServicesStubs;

class PersonApplicationServicesUpdateCustomFieldConnectionResetIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private PersonApplicationServices service;

    /**
     * The database connection is cut while "pan" is being set on a person, so the call fails with a
     * data-access error and the person row and outbox stay unchanged. Once the connection is restored, the
     * same call succeeds and stores "pan" = "ABCDE1234F", which shows the connection pool recovers on its
     * own after a reset.
     */
    @Test
    void updateCustomField_whenDatabaseConnectionIsCut_failsWithoutWritingAndSucceedsAfterRecovery() throws Exception {
        // a PM-defined "pan" and a person without it
        String pm = uid("pm");
        seedPmField(jdbc, pm, "pan", "TEXT");
        String person = seedPerson(jdbc, pm);
        var before = personRow(jdbc, pm, person);
        PersonApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // every connection through the proxy is reset
        cutDatabaseConnection();

        // the call fails and nothing is written
        Throwable failure = assertTimeoutPreemptively(HUNG_TEST_GUARD, () ->
                catchThrowable(() -> service.updateCustomField(changeCustomFieldCommand(pm, person, "pan", "ABCDE1234F"))));
        assertThat(failure).isInstanceOf(CannotCreateTransactionException.class);
        assertThat(personRow(jdbc, pm, person)).isEqualTo(before);
        assertThat(outboxEventTypes(jdbc, pm)).isEmpty();

        // after the connection is restored the same call succeeds
        healDatabaseConnection();
        service.updateCustomField(changeCustomFieldCommand(pm, person, "pan", "ABCDE1234F"));
        assertThat(personCustomFields(jdbc, pm, person).path("pan").asText()).isEqualTo("ABCDE1234F");
        assertThat(outboxEventTypes(jdbc, pm)).containsExactly(IntegrationTestFixtures.CUSTOM_FIELD_CHANGED_TYPE);
    }
}
