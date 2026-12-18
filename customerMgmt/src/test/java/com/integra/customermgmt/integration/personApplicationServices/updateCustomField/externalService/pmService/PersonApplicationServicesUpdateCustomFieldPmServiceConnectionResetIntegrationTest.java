package com.integra.customermgmt.integration.personApplicationServices.updateCustomField.externalService.pmService;

import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.changeCustomFieldCommand;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.outboxEventTypes;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.personRow;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.seedPerson;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.seedPmField;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.uid;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.reactive.function.client.WebClientRequestException;

import com.integra.customermgmt.application.KYC.Person.PersonApplicationServices;
import com.integra.customermgmt.integration.support.AbstractIntegrationTest;
import com.integra.customermgmt.integration.support.RestProgramManagerServiceStubs;

class PersonApplicationServicesUpdateCustomFieldPmServiceConnectionResetIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private PersonApplicationServices service;

    /**
     * The program-manager service drops the connection without answering. Setting "pan" fails with the
     * WebClient request error (the spec defines no mapping for this), the check was sent once, and the
     * person row and outbox are unchanged because the failure happens before any write.
     */
    @Test
    void updateCustomField_whenPmServiceDropsTheConnection_failsAndWritesNothing() {
        // pan is defined; the PM service drops the connection
        String pm = uid("pm");
        seedPmField(jdbc, pm, "pan", "TEXT");
        String person = seedPerson(jdbc, pm);
        var before = personRow(jdbc, pm, person);
        RestProgramManagerServiceStubs.pmDropsConnection(mockServerClient, pm);

        // the update fails with the request error
        assertTimeoutPreemptively(HUNG_TEST_GUARD, () ->
                assertThatThrownBy(() -> service.updateCustomField(changeCustomFieldCommand(pm, person, "pan", "ABCDE1234F")))
                        .isInstanceOf(WebClientRequestException.class));

        // the check was sent once and nothing was written
        RestProgramManagerServiceStubs.verifyIsActiveCalled(mockServerClient, pm, 1);
        assertThat(personRow(jdbc, pm, person)).isEqualTo(before);
        assertThat(outboxEventTypes(jdbc, pm)).isEmpty();
    }
}
