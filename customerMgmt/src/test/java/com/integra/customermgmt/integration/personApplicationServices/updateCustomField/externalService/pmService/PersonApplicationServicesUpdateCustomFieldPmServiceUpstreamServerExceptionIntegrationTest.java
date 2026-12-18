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
import org.springframework.web.reactive.function.client.WebClientResponseException;

import com.integra.customermgmt.application.KYC.Person.PersonApplicationServices;
import com.integra.customermgmt.integration.support.AbstractIntegrationTest;
import com.integra.customermgmt.integration.support.RestProgramManagerServiceStubs;

class PersonApplicationServicesUpdateCustomFieldPmServiceUpstreamServerExceptionIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private PersonApplicationServices service;

    /**
     * The program-manager service answers HTTP 500. RestProgramManagerService maps only 404 specially, so
     * the update fails with a WebClientResponseException carrying status 500. The check was sent once and
     * the person row and outbox are unchanged.
     */
    @Test
    void updateCustomField_whenPmServiceReturns500_failsWithServerErrorAndWritesNothing() {
        // pan is defined; the PM service fails with 500
        String pm = uid("pm");
        seedPmField(jdbc, pm, "pan", "TEXT");
        String person = seedPerson(jdbc, pm);
        var before = personRow(jdbc, pm, person);
        RestProgramManagerServiceStubs.pmServerError(mockServerClient, pm, 500);

        // the update fails with the upstream 500
        assertTimeoutPreemptively(HUNG_TEST_GUARD, () ->
                assertThatThrownBy(() -> service.updateCustomField(changeCustomFieldCommand(pm, person, "pan", "ABCDE1234F")))
                        .isInstanceOfSatisfying(WebClientResponseException.class,
                                e -> assertThat(e.getStatusCode().value()).isEqualTo(500)));

        // the check was sent once and nothing was written
        RestProgramManagerServiceStubs.verifyIsActiveCalled(mockServerClient, pm, 1);
        assertThat(personRow(jdbc, pm, person)).isEqualTo(before);
        assertThat(outboxEventTypes(jdbc, pm)).isEmpty();
    }
}
