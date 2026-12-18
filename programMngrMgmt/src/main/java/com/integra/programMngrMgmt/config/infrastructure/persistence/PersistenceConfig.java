package com.integra.programMngrMgmt.config.infrastructure.persistence;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import com.integra.common.infrastrure.presistence.JDBCQueryExecutor;
import com.integra.common.notification.NotificationRepository;
import com.integra.programMngrMgmt.config.infrastructure.serializer.SerializerConfig;
import com.integra.programMngrMgmt.infrastructure.persistence.JDBCApplicationExceptionRepository;
import com.integra.programMngrMgmt.infrastructure.persistence.JDBCNotificationRepository;
import com.integra.programMngrMgmt.infrastructure.persistence.JDBCProgramManagerRepository;

/**
 * Persistence
 */
@Configuration
@Import({ SerializerConfig.class })
public class PersistenceConfig {

	@Autowired
	NamedParameterJdbcTemplate namedParameterJdbcTemplate;

	@Autowired
	SerializerConfig aSerializerConfig;

	@Autowired
	JDBCQueryExecutor jdbcQueryExecutor;

	@Bean
	public JDBCProgramManagerRepository jdbcProgramManagerRepository() {
		return new JDBCProgramManagerRepository(namedParameterJdbcTemplate, aSerializerConfig.jsonSerializer(),
				jdbcQueryExecutor);
	}

	@Bean
	public JDBCApplicationExceptionRepository jdbcExceptionRepository() {
		return new JDBCApplicationExceptionRepository(namedParameterJdbcTemplate, aSerializerConfig.jsonSerializer(),
				jdbcQueryExecutor);
	}

	@Bean
	public NotificationRepository notificationRepository() {
		return new JDBCNotificationRepository(namedParameterJdbcTemplate, aSerializerConfig.jsonSerializer(),
				jdbcQueryExecutor);
	}
}
