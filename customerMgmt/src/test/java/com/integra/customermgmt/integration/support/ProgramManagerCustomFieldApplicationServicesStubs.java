package com.integra.customermgmt.integration.support;

import org.mockserver.client.MockServerClient;

/**
 * Upstream stubs of ProgramManagerCustomFieldApplicationServices.create. The only upstream is the
 * program-manager service.
 */
public final class ProgramManagerCustomFieldApplicationServicesStubs {

    private ProgramManagerCustomFieldApplicationServicesStubs() {
    }

    /** Every upstream answers with success: the program manager is active. */
    public static void allUpstreamsSucceed(MockServerClient client, String pm) {
        RestProgramManagerServiceStubs.pmActive(client, pm);
    }

    /** The upstream answers successfully, but reports the program manager as not active ("false"). */
    public static void programManagerNotActive(MockServerClient client, String pm) {
        RestProgramManagerServiceStubs.pmInactive(client, pm);
    }
}
