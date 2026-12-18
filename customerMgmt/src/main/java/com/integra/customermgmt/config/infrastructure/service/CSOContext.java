package com.integra.customermgmt.config.infrastructure.service;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "cso-service")
@Data
public class CSOContext {

    private String host;
    private String userRegisterEndpoint;
}
