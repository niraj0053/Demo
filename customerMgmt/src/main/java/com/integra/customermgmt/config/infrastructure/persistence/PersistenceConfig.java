package com.integra.customermgmt.config.infrastructure.persistence;

import com.integra.common.infrastrure.presistence.JDBCQueryExecutor;
import com.integra.common.notification.NotificationRepository;
import com.integra.customermgmt.config.infrastructure.serializer.SerializerConfig;
import com.integra.customermgmt.infrastructure.persistence.JDBCApplicationExceptionRepository;
import com.integra.customermgmt.infrastructure.persistence.JDBCBankDetailsRepository;
import com.integra.customermgmt.infrastructure.persistence.JDBCCustomFieldRepository;
import com.integra.customermgmt.infrastructure.persistence.JDBCCustomerRepository;
import com.integra.customermgmt.infrastructure.persistence.JDBCDomainConfigurationRepository;
import com.integra.customermgmt.infrastructure.persistence.JDBCGroupDomainConfigurationRepository;
import com.integra.customermgmt.infrastructure.persistence.JDBCGroupRepository;
import com.integra.customermgmt.infrastructure.persistence.JDBCKYCDocumentRepository;
import com.integra.customermgmt.infrastructure.persistence.JDBCMerchantRepository;
import com.integra.customermgmt.infrastructure.persistence.JDBCNotificationRepository;
import com.integra.customermgmt.infrastructure.persistence.JDBCDeviceRepository;
import com.integra.customermgmt.infrastructure.persistence.JDBCPersonRepository;
import com.integra.customermgmt.infrastructure.persistence.JDBCProgramManagerCustomFieldRepository;
import com.integra.customermgmt.infrastructure.persistence.JDBCProgramMngrDomainConfigurationRepository;
import com.integra.customermgmt.infrastructure.persistence.permission.JDBCGroupPermissionRepository;
import com.integra.customermgmt.infrastructure.persistence.permission.JDBCPersonPermissionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

/**
 * persistenceConfig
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
    public JDBCPersonRepository jdbcPersonRepository() {
        return new JDBCPersonRepository(
            namedParameterJdbcTemplate,
            aSerializerConfig.jsonSerializer(),
            jdbcQueryExecutor
        );
    }

    @Bean
    public JDBCBankDetailsRepository jdbcBankDetailsRepository() {
        return new JDBCBankDetailsRepository(
            namedParameterJdbcTemplate,
            aSerializerConfig.jsonSerializer(),
            jdbcQueryExecutor
        );
    }

    @Bean
    public JDBCCustomerRepository jdbcCustomerRepository() {
        return new JDBCCustomerRepository(
            namedParameterJdbcTemplate,
            aSerializerConfig.jsonSerializer(),
            jdbcQueryExecutor
        );
    }

    @Bean
    public JDBCKYCDocumentRepository jdbckycDocumentRepository() {
        return new JDBCKYCDocumentRepository(
            namedParameterJdbcTemplate,
            aSerializerConfig.jsonSerializer(),
            jdbcQueryExecutor
        );
    }

    @Bean
    public JDBCMerchantRepository jdbcMerchantRepository() {
        return new JDBCMerchantRepository(
            namedParameterJdbcTemplate,
            aSerializerConfig.jsonSerializer(),
            jdbcQueryExecutor
        );
    }

    @Bean
    public JDBCCustomFieldRepository jdbcCustomFieldRepository() {
        return new JDBCCustomFieldRepository(
            namedParameterJdbcTemplate,
            aSerializerConfig.jsonSerializer(),
            jdbcQueryExecutor
        );
    }

    @Bean
    public JDBCProgramManagerCustomFieldRepository jdbcProgramManagerCustomFieldRepository() {
        return new JDBCProgramManagerCustomFieldRepository(
            namedParameterJdbcTemplate,
            aSerializerConfig.jsonSerializer(),
            jdbcQueryExecutor
        );
    }

    @Bean
    public JDBCGroupRepository jdbcGroupRepository() {
        return new JDBCGroupRepository(
            namedParameterJdbcTemplate,
            aSerializerConfig.jsonSerializer(),
            jdbcQueryExecutor
        );
    }

    @Bean
    public JDBCDomainConfigurationRepository jdbcDomainConfigurationRepository() {
        return new JDBCDomainConfigurationRepository(
            namedParameterJdbcTemplate,
            aSerializerConfig.jsonSerializer(),
            jdbcQueryExecutor
        );
    }

    @Bean
    public JDBCProgramMngrDomainConfigurationRepository jdbcProgramMngrDomainConfigurationRepository() {
        return new JDBCProgramMngrDomainConfigurationRepository(
            namedParameterJdbcTemplate,
            aSerializerConfig.jsonSerializer(),
            jdbcQueryExecutor
        );
    }

    @Bean
    public JDBCGroupDomainConfigurationRepository jdbcGroupDomainConfigurationRepository() {
        return new JDBCGroupDomainConfigurationRepository(
            namedParameterJdbcTemplate,
            aSerializerConfig.jsonSerializer(),
            jdbcQueryExecutor
        );
    }

    @Bean
    public JDBCApplicationExceptionRepository jdbcExceptionRepository() {
        return new JDBCApplicationExceptionRepository(
            namedParameterJdbcTemplate,
            aSerializerConfig.jsonSerializer(),
            jdbcQueryExecutor
        );
    }

    @Bean
    public NotificationRepository notificationRepository() {
        return new JDBCNotificationRepository(
            namedParameterJdbcTemplate,
            aSerializerConfig.jsonSerializer(),
            jdbcQueryExecutor
        );
    }

    @Bean
    public JDBCPersonPermissionRepository jdbcPersonPermissionRepository() {
        return new JDBCPersonPermissionRepository(
            namedParameterJdbcTemplate,
            aSerializerConfig.jsonSerializer(),
            jdbcQueryExecutor
        );
    }

    @Bean
    public JDBCGroupPermissionRepository jdbcGroupPermissionRepository() {
        return new JDBCGroupPermissionRepository(
            namedParameterJdbcTemplate,
            aSerializerConfig.jsonSerializer(),
            jdbcQueryExecutor
        );
    }

    @Bean
    public JDBCDeviceRepository jdbcDeviceRepository() {
        return new JDBCDeviceRepository(
            namedParameterJdbcTemplate,
            aSerializerConfig.jsonSerializer(),
            jdbcQueryExecutor
        );
    }
}
