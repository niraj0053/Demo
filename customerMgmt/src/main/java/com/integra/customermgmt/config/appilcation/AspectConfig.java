package com.integra.customermgmt.config.appilcation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.context.annotation.Import;

import com.integra.customermgmt.application.Aspect.KycAspect;
import com.integra.customermgmt.config.infrastructure.persistence.PersistenceConfig;

@Configuration
@EnableAspectJAutoProxy(proxyTargetClass = true)
@Import({ PersistenceConfig.class })
public class AspectConfig {

	@Autowired
	PersistenceConfig aPersistenceConfig;

	@Bean
	public KycAspect kycAspect() {
		return new KycAspect(aPersistenceConfig.jdbcPersonRepository(),
				aPersistenceConfig.jdbcGroupDomainConfigurationRepository());
	}
}
