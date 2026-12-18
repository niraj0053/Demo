package com.integra.customermgmt.integration.infrastructure.restProgramManagerService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.integra.common.infrastrure.exception.customException.UpstreamServerException;
import com.integra.customermgmt.domain.model.ProgramManagerId;
import com.integra.customermgmt.domain.model.ProgramManagerService;
import com.integra.customermgmt.integration.support.AbstractIntegrationTest;
import com.integra.customermgmt.integration.support.RestProgramManagerServiceStubs;

class RestProgramManagerServiceConnectionResetIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private ProgramManagerService client;

    // ─── isActive ───

    /**
     * MISSING-HANDLING: a dropped connection surfaces from isActive as a raw WebClientRequestException instead of an UpstreamServerException.
     * The program manager service drops the connection without answering the isActive check for PM-RESET.
     * The client must throw an UpstreamServerException so the port layer can map the failure; the spec names no
     * error code for resets, so only the type is asserted.
     */
    @Test
    void isActive_whenUpstreamDropsTheConnection_throwsUpstreamServerException() {
        // the upstream closes the socket without a response
        String pm = "PM-RESET";
        RestProgramManagerServiceStubs.pmDropsConnection(mockServerClient, pm);

        // call the client directly under a guard so a hang cannot block the build
        Throwable thrown = assertTimeoutPreemptively(HUNG_TEST_GUARD,
                () -> catchThrowable(() -> client.isActive(new ProgramManagerId(pm))));

        // the reset must surface as an UpstreamServerException, never a silent result
        assertThat(thrown).isInstanceOf(UpstreamServerException.class);

        // the request reached the upstream once
        RestProgramManagerServiceStubs.verifyIsActiveCalled(mockServerClient, pm, 1);
    }
}
