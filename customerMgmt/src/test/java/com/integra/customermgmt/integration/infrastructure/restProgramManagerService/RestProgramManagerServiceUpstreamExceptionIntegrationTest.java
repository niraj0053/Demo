package com.integra.customermgmt.integration.infrastructure.restProgramManagerService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.integra.common.infrastrure.exception.customException.UpstreamServerException;
import com.integra.customermgmt.domain.model.ProgramManagerId;
import com.integra.customermgmt.domain.model.ProgramManagerService;
import com.integra.customermgmt.integration.support.AbstractIntegrationTest;
import com.integra.customermgmt.integration.support.RestProgramManagerServiceStubs;

class RestProgramManagerServiceUpstreamExceptionIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private ProgramManagerService client;

    // ─── isActive ───

    /**
     * MISSING-HANDLING: isActive lets the 5xx surface as a raw WebClientResponseException instead of an UpstreamServerException. The program manager service answers the isActive check for PM-500 with HTTP 500 and a JSON error body.
     * The client must report every upstream failure as an UpstreamServerException so the port layer can map it;
     * the spec has no Upstream Error Handling row for this status, so only the exception type is asserted.
     */
    @Test
    void isActive_whenUpstreamReturns500_throwsUpstreamServerException() {
        // the program manager service answers with the failure status
        String pm = "PM-500";
        RestProgramManagerServiceStubs.pmAnswersWithStatus(mockServerClient, pm, 500);

        // call the client directly and capture what it throws
        Throwable thrown = catchThrowable(() -> client.isActive(new ProgramManagerId(pm)));

        // every upstream failure must be an UpstreamServerException (no error code in the spec)
        assertThat(thrown).isInstanceOf(UpstreamServerException.class);

        // exactly one GET reached the upstream, so no silent retries
        RestProgramManagerServiceStubs.verifyIsActiveCalled(mockServerClient, pm, 1);
    }

    /**
     * MISSING-HANDLING: isActive turns an upstream 404 into a NoSuchElementException instead of an UpstreamServerException. The program manager service answers the isActive check for PM-404 with HTTP 404 and a JSON error body.
     * The client must report every upstream failure as an UpstreamServerException so the port layer can map it;
     * the spec has no Upstream Error Handling row for this status, so only the exception type is asserted.
     */
    @Test
    void isActive_whenUpstreamReturns404_throwsUpstreamServerException() {
        // the program manager service answers with the failure status
        String pm = "PM-404";
        RestProgramManagerServiceStubs.pmAnswersWithStatus(mockServerClient, pm, 404);

        // call the client directly and capture what it throws
        Throwable thrown = catchThrowable(() -> client.isActive(new ProgramManagerId(pm)));

        // every upstream failure must be an UpstreamServerException (no error code in the spec)
        assertThat(thrown).isInstanceOf(UpstreamServerException.class);

        // exactly one GET reached the upstream, so no silent retries
        RestProgramManagerServiceStubs.verifyIsActiveCalled(mockServerClient, pm, 1);
    }

    /**
     * MISSING-HANDLING: isActive lets the 4xx surface as a raw WebClientResponseException instead of an UpstreamServerException. The program manager service answers the isActive check for PM-400 with HTTP 400 and a JSON error body.
     * The client must report every upstream failure as an UpstreamServerException so the port layer can map it;
     * the spec has no Upstream Error Handling row for this status, so only the exception type is asserted.
     */
    @Test
    void isActive_whenUpstreamReturns400_throwsUpstreamServerException() {
        // the program manager service answers with the failure status
        String pm = "PM-400";
        RestProgramManagerServiceStubs.pmAnswersWithStatus(mockServerClient, pm, 400);

        // call the client directly and capture what it throws
        Throwable thrown = catchThrowable(() -> client.isActive(new ProgramManagerId(pm)));

        // every upstream failure must be an UpstreamServerException (no error code in the spec)
        assertThat(thrown).isInstanceOf(UpstreamServerException.class);

        // exactly one GET reached the upstream, so no silent retries
        RestProgramManagerServiceStubs.verifyIsActiveCalled(mockServerClient, pm, 1);
    }
}
