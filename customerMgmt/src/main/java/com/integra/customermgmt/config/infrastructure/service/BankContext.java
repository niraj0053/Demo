package com.integra.customermgmt.config.infrastructure.service;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Data;

@Data
@Configuration
@ConfigurationProperties(prefix = "bank-service")
public class BankContext {

    private String host;
    private String bankEndpoint;
    

}
