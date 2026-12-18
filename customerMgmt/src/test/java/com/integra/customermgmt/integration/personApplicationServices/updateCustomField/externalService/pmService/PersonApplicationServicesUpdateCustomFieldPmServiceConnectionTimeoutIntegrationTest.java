package com.integra.customermgmt.integration.personApplicationServices.updateCustomField.externalService.pmService;

import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.CUSTOM_FIELD_CHANGED_TYPE;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.changeCustomFieldCommand;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.outboxEventTypes;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.personCustomFields;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.seedPerson;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.seedPmField;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.uid;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.integra.customermgmt.application.KYC.Person.PersonApplicationServices;
import com.integra.customermgmt.integration.support.AbstractIntegrationTest;
import com.integra.customermgmt.integration.support.RestProgramManagerServiceStubs;

class PersonApplicationServicesUpdateCustomFieldPmServiceConnectionTimeoutIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private PersonApplicationServices service;

    /**
     * The program-manager service answers "true" only after 2000 ms. The WebClient behind
     * RestProgramManagerService has no response timeout, and the spec defines none, so the update waits for
     * the slow answer and then stores "pan" = "ABCDE1234F" and records its event. The test pins this down
     * so that adding a timeout later is a visible, deliberate change.
     */
    @Test
    void updateCustomField_whenPmServiceAnswersAfter2000ms_waitsWithoutTimeoutAndCompletes() {
        // pan is defined; the PM answers late
        String pm = uid("pm");
        seedPmField(jdbc, pm, "pan", "TEXT");
        String person = seedPerson(jdbc, pm);
        RestProgramManagerServiceStubs.pmActiveAfterDelay(mockServerClient, pm, UPSTREAM_DELAY_MS);

        // the call blocks for at least the delay and then succeeds
        long start = System.nanoTime();
        assertTimeoutPreemptively(HUNG_TEST_GUARD,
                () -> service.updateCustomField(changeCustomFieldCommand(pm, person, "pan", "ABCDE1234F")));
        assertThat((System.nanoTime() - start) / 1_000_000).isGreaterThanOrEqualTo(UPSTREAM_DELAY_MS);

        // the value and its event were written; the check was sent once
        assertThat(personCustomFields(jdbc, pm, person).path("pan").asText()).isEqualTo("ABCDE1234F");
        assertThat(outboxEventTypes(jdbc, pm)).containsExactly(CUSTOM_FIELD_CHANGED_TYPE);
        RestProgramManagerServiceStubs.verifyIsActiveCalled(mockServerClient, pm, 1);
    }
}
