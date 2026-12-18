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
import org.springframework.web.reactive.function.client.WebClientRequestException;

import com.integra.customermgmt.application.KYC.CustomField.ProgramManager.ProgramManagerCustomFieldApplicationServices;
import com.integra.customermgmt.integration.support.AbstractIntegrationTest;
import com.integra.customermgmt.integration.support.RestProgramManagerServiceStubs;

class ProgramManagerCustomFieldApplicationServicesCreatePmServiceConnectionResetIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private ProgramManagerCustomFieldApplicationServices service;

    /**
     * The program-manager service drops the connection without answering. Creating "pan" fails with the
     * WebClient request error (no mapping is spec'd), the check was sent once, and no definition or event is
     * stored.
     */
    @Test
    void create_whenPmServiceDropsTheConnection_failsAndWritesNothing() {
        // the PM service drops the connection
        String pm = uid("pm");
        RestProgramManagerServiceStubs.pmDropsConnection(mockServerClient, pm);

        // creation fails with the request error
        assertTimeoutPreemptively(HUNG_TEST_GUARD, () ->
                assertThatThrownBy(() -> service.create(createFieldCommand(pm, "pan", "TEXT", false, false, "Permanent account number")))
                        .isInstanceOf(WebClientRequestException.class));

        // the check was sent once and nothing was written
        RestProgramManagerServiceStubs.verifyIsActiveCalled(mockServerClient, pm, 1);
        assertThat(pmField(jdbc, pm, "pan")).isEmpty();
        assertThat(outboxEventTypes(jdbc, pm)).isEmpty();
    }
}
