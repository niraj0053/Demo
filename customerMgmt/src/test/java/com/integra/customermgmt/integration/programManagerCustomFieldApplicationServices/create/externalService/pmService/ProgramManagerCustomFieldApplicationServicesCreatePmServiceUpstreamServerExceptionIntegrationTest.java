package com.integra.customermgmt.integration.programManagerCustomFieldApplicationServices.create.externalService.pmService;

import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.createFieldCommand;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.outboxEventTypes;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.pmField;
import static com.integra.customermgmt.integration.support.IntegrationTestFixtures.uid;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import com.integra.customermgmt.application.KYC.CustomField.ProgramManager.ProgramManagerCustomFieldApplicationServices;
import com.integra.customermgmt.integration.support.AbstractIntegrationTest;
import com.integra.customermgmt.integration.support.RestProgramManagerServiceStubs;

class ProgramManagerCustomFieldApplicationServicesCreatePmServiceUpstreamServerExceptionIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private ProgramManagerCustomFieldApplicationServices service;

    /**
     * The program-manager service answers HTTP 500. RestProgramManagerService maps only 404 specially, so
     * creating "pan" fails with a WebClientResponseException carrying status 500, the check was sent once,
     * and no definition or event is stored.
     */
    @Test
    void create_whenPmServiceReturns500_failsWithServerErrorAndWritesNothing() {
        // the PM service fails with 500
        String pm = uid("pm");
        RestProgramManagerServiceStubs.pmServerError(mockServerClient, pm, 500);

        // creation fails with the upstream 500
        assertTimeoutPreemptively(HUNG_TEST_GUARD, () ->
                assertThatThrownBy(() -> service.create(createFieldCommand(pm, "pan", "TEXT", false, false, "Permanent account number")))
                        .isInstanceOfSatisfying(WebClientResponseException.class,
                                e -> assertThat(e.getStatusCode().value()).isEqualTo(500)));

        // the check was sent once and nothing was written
        RestProgramManagerServiceStubs.verifyIsActiveCalled(mockServerClient, pm, 1);
        assertThat(pmField(jdbc, pm, "pan")).isEmpty();
        assertThat(outboxEventTypes(jdbc, pm)).isEmpty();
    }
}
