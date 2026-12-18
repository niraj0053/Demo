package com.integra.customermgmt.config.infrastructure.service;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

import reactor.netty.http.client.HttpClient;
import reactor.netty.resources.ConnectionProvider;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import org.springframework.http.client.reactive.ReactorClientHttpConnector;

import com.integra.customermgmt.infrastructure.services.RestBankDetailsService;
import com.integra.customermgmt.infrastructure.services.RestProgramManagerService;

/**
 * ServicesConfig
 */
@Configuration
public class ServiceConfig {

	@Autowired
	private BankContext bankContext;

	@Bean
	public WebClient.Builder webClientBuilder() {
		return WebClient.builder();
	}

	@Value("${webclient.maxConnection}")
	private Integer maxConnection;

	// private Long maxIdleTime;

	// private Long maxLifeTime;

	// private Integer pendingAcquireMaxCount;

	// private Long pendingAcquireTimeout;

	public ConnectionProvider connectionProvider() {
		return ConnectionProvider
				.builder("webclient-conn-pool")
				.maxConnections(maxConnection)
				// .maxIdleTime(Duration.ofMillis(maxIdleTime))
				// .maxLifeTime(Duration.ofMillis(maxLifeTime))
				// .pendingAcquireMaxCount(pendingAcquireMaxCount)
				// .pendingAcquireTimeout(Duration.ofMillis(pendingAcquireTimeout))
				.build();
	}

	public WebClient.Builder webclientBuilder() {
		HttpClient httpClient = HttpClient.create(connectionProvider());
		return WebClient.builder().clientConnector(new ReactorClientHttpConnector(httpClient));
	}

	@Bean
	public RestProgramManagerService restProgramManagerService() {
		return new RestProgramManagerService(webClientBuilder());
	}

	@Bean
	public RestBankDetailsService restBankDetailsService(WebClient.Builder webClientBuilder) {
		return new RestBankDetailsService(webClientBuilder, bankContext);
	}
}
