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

class ProgramManagerCustomFieldApplicationServicesCreateConnectionResetIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private ProgramManagerCustomFieldApplicationServices service;

    /**
     * The database connection is cut while the program manager creates "pan", so creation fails with a
     * data-access error and no definition or event is stored. Once the connection is restored the same
     * creation succeeds, showing the pool recovers after a reset.
     */
    @Test
    void create_whenDatabaseConnectionIsCut_failsWithoutWritingAndSucceedsAfterRecovery() throws Exception {
        // the PM is active
        String pm = uid("pm");
        ProgramManagerCustomFieldApplicationServicesStubs.allUpstreamsSucceed(mockServerClient, pm);

        // every connection through the proxy is reset
        cutDatabaseConnection();

        // creation fails and nothing is written
        Throwable failure = assertTimeoutPreemptively(HUNG_TEST_GUARD, () -> catchThrowable(() ->
                service.create(createFieldCommand(pm, "pan", "TEXT", false, false, "Permanent account number"))));
        assertThat(failure).isInstanceOf(CannotCreateTransactionException.class);
        assertThat(pmField(jdbc, pm, "pan")).isEmpty();
        assertThat(outboxEventTypes(jdbc, pm)).isEmpty();

        // after the connection is restored the same creation succeeds
        healDatabaseConnection();
        service.create(createFieldCommand(pm, "pan", "TEXT", false, false, "Permanent account number"));
        assertThat(pmField(jdbc, pm, "pan")).isPresent();
    }
}
