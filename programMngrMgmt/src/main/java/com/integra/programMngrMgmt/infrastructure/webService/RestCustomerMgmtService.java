package com.integra.programMngrMgmt.infrastructure.webService;

import com.integra.programMngrMgmt.config.infrastructure.service.CustomerMgmtContext;
import com.integra.programMngrMgmt.domain.model.CustomerMgmtService;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClient.Builder;

public class RestCustomerMgmtService implements CustomerMgmtService {

    private WebClient.Builder webClientBuilder;
    private CustomerMgmtContext context;

    public RestCustomerMgmtService(
        Builder webClientBuilder,
        CustomerMgmtContext context
    ) {
        super();
        this.webClientBuilder = webClientBuilder;
        this.context = context;
    }

    @Override
    public Boolean isDomainConfigurationPresent() {
        String path = context.getDomainConfiguration().getIsPresent();
        String url = context.getHost() + path;

        Boolean exists = webClientBuilder
            .build()
            .get()
            .uri(url)
            .retrieve()
            .bodyToMono(Boolean.class)
            .block();

        return exists;
    }
}
