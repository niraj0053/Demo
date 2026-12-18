package com.integra.customermgmt.integration.support;

import org.mockserver.client.MockServerClient;

/**
 * Upstream stubs of PersonApplicationServices.updateCustomField / updateCustomFields (and of the
 * search-key listener path they trigger). The only upstream is the program-manager service.
 */
public final class PersonApplicationServicesStubs {

    private PersonApplicationServicesStubs() {
    }

    /** Every upstream answers with success: the program manager is active. */
    public static void allUpstreamsSucceed(MockServerClient client, String pm) {
        RestProgramManagerServiceStubs.pmActive(client, pm);
    }
}
