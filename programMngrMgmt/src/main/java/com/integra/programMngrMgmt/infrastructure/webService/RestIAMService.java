package com.integra.programMngrMgmt.infrastructure.webService;

import com.integra.programMngrMgmt.config.infrastructure.service.IAMContext;
import com.integra.programMngrMgmt.domain.model.IAMService;
import org.springframework.web.reactive.function.client.WebClient;

public class RestIAMService implements IAMService {

    private WebClient.Builder webClientBuilder;
    private IAMContext context;

    public RestIAMService(
        WebClient.Builder webClientBuilder,
        IAMContext context
    ) {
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
