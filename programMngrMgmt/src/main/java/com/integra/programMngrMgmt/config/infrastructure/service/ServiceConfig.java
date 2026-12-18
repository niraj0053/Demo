package com.integra.programMngrMgmt.config.infrastructure.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.web.reactive.function.client.WebClient;

import com.integra.programMngrMgmt.config.infrastructure.serializer.SerializerConfig;
import com.integra.programMngrMgmt.infrastructure.webService.RestCustomerMgmtService;
import com.integra.programMngrMgmt.infrastructure.webService.RestIAMService;
import com.integra.programMngrMgmt.infrastructure.webService.RestWalletComplianceService;

/**
 * ServicesConfig
 */
@Configuration
@Import({ SerializerConfig.class })
public class ServiceConfig {

	@Autowired
	WalletComplianceContext walletComplianceContext;

	@Autowired
	CustomerMgmtContext customerMgmtContext;

	@Autowired
	IAMContext iamContext;

	@Bean
	public WebClient.Builder webClientBuilder() {
		return WebClient.builder();
	}

	@Bean
	public RestWalletComplianceService restWalletComplainceService() {
		return new RestWalletComplianceService(webClientBuilder(), walletComplianceContext);
	}

	@Bean
	public RestCustomerMgmtService restCustomerMgmtService() {
		return new RestCustomerMgmtService(webClientBuilder(), customerMgmtContext);
	}

	@Bean
	public RestIAMService restIAMService() {
		return new RestIAMService(webClientBuilder(), iamContext);
	}

}
