package com.integra.programMngrMgmt.config.infrastructure.service;

import com.integra.programMngrMgmt.config.YamlPropertySourceFactory;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

@Configuration
@ConfigurationProperties(prefix = "customermgmt")
@PropertySource(
    value = "classpath:remoteResources.yml",
    factory = YamlPropertySourceFactory.class
)
@Data
public class CustomerMgmtContext {

    private String host;
    private DomainConfiguration domainConfiguration;

    @Data
    public static class DomainConfiguration {

        private String isPresent;
    }
}
