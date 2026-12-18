package com.integra.customermgmt.integration.personApplicationServices.updateCustomField.database;

import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.changeCustomFieldCommand;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.outboxEventTypes;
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

class PersonApplicationServicesUpdateCustomFieldConnectionTimeoutIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private PersonApplicationServices service;

    /**
     * Every database round trip is delayed by 6000 ms, longer than the 2000 ms pool connection timeout and
     * the 3 s JDBC socket timeout. Setting "pan" on a person fails fast with a data-access error instead of
     * hanging, and the person row and outbox are unchanged once the latency is removed. The spec defines no
     * error code for this, so the propagated exception is asserted.
     */
    @Test
    void updateCustomField_whenDatabaseAnswersAfter6000ms_failsWithoutWritingAnything() throws Exception {
        // a PM-defined "pan" and a person without it
        String pm = uid("pm");
        seedPmField(jdbc, pm, "pan", "TEXT");
        String person = seedPerson(jdbc, pm);
        var before = personRow(jdbc, pm, person);
        PersonApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // every DB response through the proxy is delayed by 6000 ms
        addDatabaseLatency(DB_LATENCY_MS);

        // the call fails within the guard instead of hanging
        Throwable failure = assertTimeoutPreemptively(HUNG_TEST_GUARD, () ->
                catchThrowable(() -> service.updateCustomField(changeCustomFieldCommand(pm, person, "pan", "ABCDE1234F"))));
        assertThat(failure).isInstanceOf(CannotCreateTransactionException.class);

        // nothing was persisted
        healDatabaseConnection();
        assertThat(personRow(jdbc, pm, person)).isEqualTo(before);
        assertThat(outboxEventTypes(jdbc, pm)).isEmpty();
    }
}
