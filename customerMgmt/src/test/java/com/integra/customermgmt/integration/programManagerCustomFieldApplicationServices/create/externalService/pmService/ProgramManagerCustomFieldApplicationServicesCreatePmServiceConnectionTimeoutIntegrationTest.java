package com.integra.customermgmt.integration.programManagerCustomFieldApplicationServices.create.externalService.pmService;

import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.createFieldCommand;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.fields;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.personRows;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.pmField;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.seedPerson;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.uid;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.integra.customermgmt.application.KYC.CustomField.ProgramManager.ProgramManagerCustomFieldApplicationServices;
import com.integra.customermgmt.integration.support.AbstractIntegrationTest;
import com.integra.customermgmt.integration.support.RestProgramManagerServiceStubs;

class ProgramManagerCustomFieldApplicationServicesCreatePmServiceConnectionTimeoutIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private ProgramManagerCustomFieldApplicationServices service;

    /**
     * The program-manager service answers "true" only after 2000 ms. No response timeout is configured on the
     * WebClient and the spec defines none, so creating "pan" waits and then stores only the definition; the
     * existing person stays untouched. Pinning this makes a future timeout a visible, deliberate change.
     */
    @Test
    void create_whenPmServiceAnswersAfter2000ms_waitsWithoutTimeoutAndStoresOnlyTheDefinition() {
        // an existing person; the PM answers late
        String pm = uid("pm");
        seedPerson(jdbc, pm, fields("State", "KA"), Map.of());
        var personsBefore = personRows(jdbc, pm);
        RestProgramManagerServiceStubs.pmActiveAfterDelay(mockServerClient, pm, UPSTREAM_DELAY_MS);

        // the call blocks for at least the delay and then succeeds
        long start = System.nanoTime();
        assertTimeoutPreemptively(HUNG_TEST_GUARD, () ->
                service.create(createFieldCommand(pm, "pan", "TEXT", false, false, "Permanent account number")));
        assertThat((System.nanoTime() - start) / 1_000_000).isGreaterThanOrEqualTo(UPSTREAM_DELAY_MS);

        // only the definition was written; the check was sent once
        assertThat(pmField(jdbc, pm, "pan")).isPresent();
        assertThat(personRows(jdbc, pm)).isEqualTo(personsBefore);
        RestProgramManagerServiceStubs.verifyIsActiveCalled(mockServerClient, pm, 1);
    }
}
