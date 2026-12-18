package com.integra.programMngrMgmt.infrastructure.webService;

import com.integra.programMngrMgmt.config.infrastructure.service.WalletComplianceContext;
import com.integra.programMngrMgmt.domain.model.WalletComplianceService;
import org.springframework.web.reactive.function.client.WebClient;

public class RestWalletComplianceService implements WalletComplianceService {

    private WebClient.Builder webClientBuilder;
    private WalletComplianceContext context;

    public RestWalletComplianceService(
        WebClient.Builder webClientBuilder,
        WalletComplianceContext context
    ) {
        this.webClientBuilder = webClientBuilder;
        this.context = context;
    }

    @Override
    public Boolean regulatoryAuthorityFullKycExists() {
        String path = context
            .getFullKycLimits()
            .getRegulatoryAuthorityLimitsExistsPath();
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

    @Override
    public Boolean issuerFullKycExists() {
        String path = context.getFullKycLimits().getIssuerLimitsExistsPath();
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

    @Override
    public Boolean regulatoryAuthorityMinimalKycExists() {
        String path = context
            .getMinimalKycLimits()
            .getRegulatoryAuthorityLimitsExistsPath();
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

    @Override
    public Boolean issuerMinimalKycExists() {
        String path = context.getMinimalKycLimits().getIssuerLimitsExistsPath();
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

    @Override
    public Boolean regulatoryAuthorityNoKycExists() {
        String path = context
            .getNoKycLimits()
            .getRegulatoryAuthorityLimitsExistsPath();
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

    @Override
    public Boolean issuerNoKycExists() {
        String path = context.getNoKycLimits().getIssuerLimitsExistsPath();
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

    @Override
    public Boolean regulatoryAuthorityFullKycWalletVelocityExists() {
        String path = context
            .getFullKycVelocity()
            .getRegulatoryAuthorityVelocityExistsPath();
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

    @Override
    public Boolean regulatoryAuthorityMinimalKycWalletVelocityExists() {
        String path = context
            .getMinimalKycVelocity()
            .getRegulatoryAuthorityVelocityExistsPath();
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

    @Override
    public Boolean regulatoryAuthorityNoKycWalletVelocityExists() {
        String path = context
            .getNoKycVelocity()
            .getRegulatoryAuthorityVelocityExistsPath();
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

    @Override
    public Boolean issuerFullKycWalletVelocityExists() {
        String path = context
            .getFullKycVelocity()
            .getIssuerVelocityExistsPath();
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

    @Override
    public Boolean issuerMinimalKycWalletVelocityExists() {
        String path = context
            .getMinimalKycVelocity()
            .getIssuerVelocityExistsPath();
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

    @Override
    public Boolean issuerNoKycWalletVelocityExists() {
        String path = context.getNoKycVelocity().getIssuerVelocityExistsPath();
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
