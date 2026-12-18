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

class RestProgramManagerServiceConnectionTimeoutIntegrationTest extends AbstractIntegrationTest {

    /** Stub delay, far longer than the bound the client is expected to respect. */
    private static final long STUB_DELAY_MS = 15_000;

    /** The client must give up within this bound, shorter than the stub delay. */
    private static final Duration EXPECTED_BOUND = Duration.ofSeconds(8);

    @Autowired
    private ProgramManagerService client;

    // ─── isActive ───

    /**
     * MISSING-HANDLING: the WebClient used by RestProgramManagerService configures no connect or response timeout, so isActive waits for the slow upstream instead of failing.
     * The program manager service answers the isActive check for PM-SLOW only after 15000 ms. The client must give
     * up within 8 seconds and throw an UpstreamServerException so a hung upstream cannot block the caller; the spec
     * names no error code for timeouts, so only the type is asserted.
     */
    @Test
    void isActive_whenUpstreamAnswersAfter15000ms_throwsUpstreamServerExceptionWithinBound() {
        // the upstream answers only after 15 seconds
        String pm = "PM-SLOW";
        RestProgramManagerServiceStubs.pmActiveAfterDelay(mockServerClient, pm, STUB_DELAY_MS);

        // call the client under a bound shorter than the delay; a missing timeout fails this guard
        Throwable thrown = assertTimeoutPreemptively(EXPECTED_BOUND,
                () -> catchThrowable(() -> client.isActive(new ProgramManagerId(pm))));

        // the timeout must surface as an UpstreamServerException
        assertThat(thrown).isInstanceOf(UpstreamServerException.class);

        // the request did reach the upstream
        RestProgramManagerServiceStubs.verifyIsActiveCalled(mockServerClient, pm, 1);
    }
}
