package com.integra.customermgmt.integration.programManagerCustomFieldApplicationServices.create.database;

import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.createFieldCommand;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.outboxEventTypes;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.pmField;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.uid;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.CannotCreateTransactionException;

import com.integra.customermgmt.application.KYC.CustomField.ProgramManager.ProgramManagerCustomFieldApplicationServices;
import com.integra.customermgmt.integration.support.AbstractIntegrationTest;
import com.integra.customermgmt.integration.support.ProgramManagerCustomFieldApplicationServicesStubs;

class ProgramManagerCustomFieldApplicationServicesCreateConnectionTimeoutIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private ProgramManagerCustomFieldApplicationServices service;

    /**
     * Every database round trip is delayed by 6000 ms, longer than the 2000 ms pool connection timeout and
     * the 3 s JDBC socket timeout. Creating "pan" fails fast with a data-access error instead of hanging and
     * no definition or event is stored. The spec defines no error code for this, so the propagated exception
     * is asserted.
     */
    @Test
    void create_whenDatabaseAnswersAfter6000ms_failsWithoutWritingAnything() throws Exception {
        // the PM is active
        String pm = uid("pm");
        ProgramManagerCustomFieldApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // every DB response through the proxy is delayed by 6000 ms
        addDatabaseLatency(DB_LATENCY_MS);

        // creation fails within the guard instead of hanging
        Throwable failure = assertTimeoutPreemptively(HUNG_TEST_GUARD, () -> catchThrowable(() ->
                service.create(createFieldCommand(pm, "pan", "TEXT", false, false, "Permanent account number"))));
        assertThat(failure).isInstanceOf(CannotCreateTransactionException.class);

        // nothing was persisted
        healDatabaseConnection();
        assertThat(pmField(jdbc, pm, "pan")).isEmpty();
        assertThat(outboxEventTypes(jdbc, pm)).isEmpty();
    }
}
