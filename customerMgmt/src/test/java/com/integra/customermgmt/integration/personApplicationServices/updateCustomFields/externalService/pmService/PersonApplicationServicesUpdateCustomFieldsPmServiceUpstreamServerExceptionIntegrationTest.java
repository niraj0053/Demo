package com.integra.customermgmt.integration.personApplicationServices.updateCustomFields.externalService.pmService;

import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.changeCustomFieldsCommand;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.fields;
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

class PersonApplicationServicesUpdateCustomFieldsPmServiceUpstreamServerExceptionIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private PersonApplicationServices service;

    /**
     * The program-manager service answers HTTP 500. RestProgramManagerService maps only 404 specially, so a
     * request setting "pan" and "city" fails with a WebClientResponseException carrying status 500, the
     * check was sent once, and the person and outbox are unchanged.
     */
    @Test
    void updateCustomFields_whenPmServiceReturns500_failsWithServerErrorAndWritesNothing() {
        // pan and city are defined; the PM service fails with 500
        String pm = uid("pm");
        seedPmField(jdbc, pm, "pan", "TEXT");
        seedPmField(jdbc, pm, "city", "TEXT");
        String person = seedPerson(jdbc, pm);
        var before = personRow(jdbc, pm, person);
        RestProgramManagerServiceStubs.pmServerError(mockServerClient, pm, 500);

        // the request fails with the upstream 500
        assertTimeoutPreemptively(HUNG_TEST_GUARD, () ->
                assertThatThrownBy(() -> service.updateCustomFields(changeCustomFieldsCommand(pm, person,
                        fields("pan", "ABCDE1234F", "city", "Mysuru"))))
                        .isInstanceOfSatisfying(WebClientResponseException.class,
                                e -> assertThat(e.getStatusCode().value()).isEqualTo(500)));

        // the check was sent once and nothing was written
        RestProgramManagerServiceStubs.verifyIsActiveCalled(mockServerClient, pm, 1);
        assertThat(personRow(jdbc, pm, person)).isEqualTo(before);
        assertThat(outboxEventTypes(jdbc, pm)).isEmpty();
    }
}
