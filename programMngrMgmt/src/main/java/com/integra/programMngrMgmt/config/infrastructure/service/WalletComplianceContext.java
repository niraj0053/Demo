package com.integra.programMngrMgmt.config.infrastructure.service;

import com.integra.programMngrMgmt.config.YamlPropertySourceFactory;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

@Configuration
@ConfigurationProperties(prefix = "wallet-compliance")
@PropertySource(
    value = "classpath:remoteResources.yml",
    factory = YamlPropertySourceFactory.class
)
@Data
public class WalletComplianceContext {

    private String host;

    private FullKycLimits fullKycLimits;
    private MinimalKycLimits minimalKycLimits;
    private NoKycLimits noKycLimits;
    private FullKycVelocity fullKycVelocity;
    private MinimalKycVelocity minimalKycVelocity;
    private NoKycVelocity noKycVelocity;

    @Data
    public static class FullKycLimits {

        private String regulatoryAuthorityLimitsExistsPath;
        private String issuerLimitsExistsPath;
    }

    @Data
    public static class MinimalKycLimits {

        private String regulatoryAuthorityLimitsExistsPath;
        private String issuerLimitsExistsPath;
    }

    @Data
    public static class NoKycLimits {

        private String regulatoryAuthorityLimitsExistsPath;
        private String issuerLimitsExistsPath;
    }

    @Data
    public static class FullKycVelocity {

        private String regulatoryAuthorityVelocityExistsPath;
        private String issuerVelocityExistsPath;
    }

    @Data
    public static class MinimalKycVelocity {

        private String regulatoryAuthorityVelocityExistsPath;
        private String issuerVelocityExistsPath;
    }

    @Data
    public static class NoKycVelocity {

        private String regulatoryAuthorityVelocityExistsPath;
        private String issuerVelocityExistsPath;
    }
}
