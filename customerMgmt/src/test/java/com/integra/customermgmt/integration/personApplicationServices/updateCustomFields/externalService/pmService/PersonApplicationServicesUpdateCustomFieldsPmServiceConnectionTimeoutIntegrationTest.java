package com.integra.customermgmt.integration.personApplicationServices.updateCustomFields.externalService.pmService;

import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.CUSTOM_FIELD_CHANGED_TYPE;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.changeCustomFieldsCommand;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.fields;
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

class PersonApplicationServicesUpdateCustomFieldsPmServiceConnectionTimeoutIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private PersonApplicationServices service;

    /**
     * The program-manager service answers "true" only after 2000 ms. No response timeout is configured on the
     * WebClient and the spec defines none, so the request waits and then stores "pan" and "city" with one
     * event each. Pinning this makes a future timeout a visible, deliberate change.
     */
    @Test
    void updateCustomFields_whenPmServiceAnswersAfter2000ms_waitsWithoutTimeoutAndCompletes() {
        // pan and city are defined; the PM answers late
        String pm = uid("pm");
        seedPmField(jdbc, pm, "pan", "TEXT");
        seedPmField(jdbc, pm, "city", "TEXT");
        String person = seedPerson(jdbc, pm);
        RestProgramManagerServiceStubs.pmActiveAfterDelay(mockServerClient, pm, UPSTREAM_DELAY_MS);

        // the call blocks for at least the delay and then succeeds
        long start = System.nanoTime();
        assertTimeoutPreemptively(HUNG_TEST_GUARD, () ->
                service.updateCustomFields(changeCustomFieldsCommand(pm, person, fields("pan", "ABCDE1234F", "city", "Mysuru"))));
        assertThat((System.nanoTime() - start) / 1_000_000).isGreaterThanOrEqualTo(UPSTREAM_DELAY_MS);

        // both values and both events were written; the check was sent once
        assertThat(personCustomFields(jdbc, pm, person).path("pan").asText()).isEqualTo("ABCDE1234F");
        assertThat(personCustomFields(jdbc, pm, person).path("city").asText()).isEqualTo("Mysuru");
        assertThat(outboxEventTypes(jdbc, pm)).containsOnly(CUSTOM_FIELD_CHANGED_TYPE).hasSize(2);
        RestProgramManagerServiceStubs.verifyIsActiveCalled(mockServerClient, pm, 1);
    }
}
