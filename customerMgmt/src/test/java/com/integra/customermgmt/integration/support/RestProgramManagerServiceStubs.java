package com.integra.customermgmt.integration.support;

import static org.mockserver.model.HttpRequest.request;
import static org.mockserver.model.HttpResponse.response;

import java.util.concurrent.TimeUnit;

import org.mockserver.client.MockServerClient;
import org.mockserver.model.HttpError;
import org.mockserver.model.HttpRequest;
import org.mockserver.verify.VerificationTimes;

/**
 * MockServer stubs of the program-manager service as called by RestProgramManagerService:
 * {@code GET /programManager/{id}/isActive}, answered with a plain "true" / "false" body.
 */
public final class RestProgramManagerServiceStubs {

    private RestProgramManagerServiceStubs() {
    }

    /** The isActive request for the program manager. */
    public static HttpRequest isActiveRequest(String pm) {
        return request().withMethod("GET").withPath("/programManager/" + pm + "/isActive");
    }

    /** The program manager is active. */
    public static void pmActive(MockServerClient client, String pm) {
        client.when(isActiveRequest(pm)).respond(response().withStatusCode(200)
                .withHeader("Content-Type", "application/json").withBody("true"));
    }

    /** The program manager exists but is not active. */
    public static void pmInactive(MockServerClient client, String pm) {
        client.when(isActiveRequest(pm)).respond(response().withStatusCode(200)
                .withHeader("Content-Type", "application/json").withBody("false"));
    }

    /** The program manager is active, but the answer arrives only after {@code delayMs}. */
    public static void pmActiveAfterDelay(MockServerClient client, String pm, long delayMs) {
        client.when(isActiveRequest(pm)).respond(response().withStatusCode(200)
                .withHeader("Content-Type", "application/json").withBody("true")
                .withDelay(TimeUnit.MILLISECONDS, delayMs));
    }

    /** The service drops the connection without answering. */
    public static void pmDropsConnection(MockServerClient client, String pm) {
        client.when(isActiveRequest(pm)).error(HttpError.error().withDropConnection(true));
    }

    /** The service answers with the given 5xx status. */
    public static void pmServerError(MockServerClient client, String pm, int status) {
        client.when(isActiveRequest(pm)).respond(response().withStatusCode(status).withBody("upstream failure"));
    }

    /** The service answers the isActive check with the given status and a JSON error body. */
    public static void pmAnswersWithStatus(MockServerClient client, String pm, int status) {
        client.when(isActiveRequest(pm)).respond(response().withStatusCode(status)
                .withHeader("Content-Type", "application/json")
                .withBody("{\"error_description\":\"program manager service answered " + status + "\"}"));
    }

    /** Verifies the isActive check was sent exactly {@code times} times. */
    public static void verifyIsActiveCalled(MockServerClient client, String pm, int times) {
        client.verify(isActiveRequest(pm).withHeader("Accept", "application/json"), VerificationTimes.exactly(times));
    }
}
