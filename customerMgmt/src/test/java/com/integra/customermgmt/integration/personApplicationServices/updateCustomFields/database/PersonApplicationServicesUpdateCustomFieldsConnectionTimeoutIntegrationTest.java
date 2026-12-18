package com.integra.customermgmt.integration.personApplicationServices.updateCustomFields.database;

import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.changeCustomFieldsCommand;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.fields;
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

class PersonApplicationServicesUpdateCustomFieldsConnectionTimeoutIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private PersonApplicationServices service;

    /**
     * Every database round trip is delayed by 6000 ms, longer than the 2000 ms pool connection timeout and the
     * 3 s JDBC socket timeout. A request setting "pan" and "city" fails fast with a data-access error instead
     * of hanging, and the person and outbox are unchanged. The spec defines no error code for this, so the
     * propagated exception is asserted.
     */
    @Test
    void updateCustomFields_whenDatabaseAnswersAfter6000ms_failsWithoutWritingAnything() throws Exception {
        // pan and city are defined; the person holds neither
        String pm = uid("pm");
        seedPmField(jdbc, pm, "pan", "TEXT");
        seedPmField(jdbc, pm, "city", "TEXT");
        String person = seedPerson(jdbc, pm);
        var before = personRow(jdbc, pm, person);
        PersonApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // every DB response through the proxy is delayed by 6000 ms
        addDatabaseLatency(DB_LATENCY_MS);

        // the request fails within the guard instead of hanging
        Throwable failure = assertTimeoutPreemptively(HUNG_TEST_GUARD, () -> catchThrowable(() ->
                service.updateCustomFields(changeCustomFieldsCommand(pm, person, fields("pan", "ABCDE1234F", "city", "Mysuru")))));
        assertThat(failure).isInstanceOf(CannotCreateTransactionException.class);

        // nothing was persisted
        healDatabaseConnection();
        assertThat(personRow(jdbc, pm, person)).isEqualTo(before);
        assertThat(outboxEventTypes(jdbc, pm)).isEmpty();
    }
}
