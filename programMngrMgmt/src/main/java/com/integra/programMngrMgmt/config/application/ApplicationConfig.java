package com.integra.programMngrMgmt.config.application;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import com.integra.programMngrMgmt.application.ProgramManagerApplicationServices;
import com.integra.programMngrMgmt.config.infrastructure.persistence.PersistenceConfig;
import com.integra.programMngrMgmt.config.infrastructure.service.ServiceConfig;
import com.integra.programMngrMgmt.config.ports.adapter.notification.NotificationPublisherConfig;

/**
 * ApplicationConfig
 */
@Configuration
@Import({ PersistenceConfig.class, NotificationPublisherConfig.class })
public class ApplicationConfig {

	@Autowired
	PersistenceConfig persistenceConfig;

	@Autowired
	NotificationPublisherConfig notificationPublisherConfig;

	@Autowired
	ServiceConfig serviceConfig;

	@Bean
	public ProgramManagerApplicationServices programManagerApplicationServices() {
		return new ProgramManagerApplicationServices(persistenceConfig.jdbcProgramManagerRepository(),
				serviceConfig.restWalletComplainceService(), serviceConfig.restIAMService(),
				serviceConfig.restCustomerMgmtService(), notificationPublisherConfig.notificationPublisher());
	}

}
