package com.integra.customermgmt.config.appilcation;

import com.integra.customermgmt.application.Customer.CustomerApplicationServices;
import com.integra.customermgmt.application.DomainConfiguration.DomainConfigurationApplicationService;
import com.integra.customermgmt.application.DomainConfiguration.GroupDomainConfiguration.GroupDomainConfigurationApplicationService;
import com.integra.customermgmt.application.DomainConfiguration.ProgramManagerDomainConfiguration.ProgramMngrDomainConfigurationApplicationService;
import com.integra.customermgmt.application.Group.GroupApplicationServices;
import com.integra.customermgmt.application.KYC.CustomField.CustomFieldApplicationServices;
import com.integra.customermgmt.application.KYC.CustomField.ProgramManager.ProgramManagerCustomFieldApplicationServices;
import com.integra.customermgmt.application.KYC.KYCApplicationServices;
import com.integra.customermgmt.application.KYC.Merchant.MerchantApplicationServices;
import com.integra.customermgmt.application.KYC.Person.PersonApplicationServices;
import com.integra.customermgmt.application.Permission.groupPermission.GroupPermissionApplicationService;
import com.integra.customermgmt.application.Permission.personPermission.PersonPermissionApplicationService;
import com.integra.customermgmt.config.KafkaConfig;
import com.integra.customermgmt.config.domain.model.DomainServiceConfig;
import com.integra.customermgmt.config.infrastructure.persistence.PersistenceConfig;
import com.integra.customermgmt.config.infrastructure.service.ServiceConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/**
 * applicationConfig
 */
@Configuration
@Import(
    {
        PersistenceConfig.class,
        KafkaConfig.class,
        ServiceConfig.class,
        DomainServiceConfig.class,
    }
)
public class ApplicationConfig {

    @Autowired
    PersistenceConfig aPersistenceConfig;

    @Autowired
    KafkaConfig aKafkaConfig;

    @Autowired
    ServiceConfig serviceConfig;

    @Autowired
    DomainServiceConfig domainServiceConfig;

    @Bean
    public KYCApplicationServices kycApplicationServices() {
        return new KYCApplicationServices(
            aPersistenceConfig.jdbckycDocumentRepository(),
            aPersistenceConfig.jdbcPersonRepository(),
            domainServiceConfig.personValidationService(),
            aKafkaConfig.notificationPublisher(),
            serviceConfig.restProgramManagerService()
        );
    }

    @Bean
    public CustomerApplicationServices customerApplicationServices() {
        return new CustomerApplicationServices(
            aPersistenceConfig.jdbcCustomerRepository(),
            aKafkaConfig.notificationPublisher()
        );
    }

    @Bean
    public MerchantApplicationServices merchantApplicationServices() {
        return new MerchantApplicationServices(
            aPersistenceConfig.jdbcMerchantRepository(),
            serviceConfig.restProgramManagerService(),
            aKafkaConfig.notificationPublisher()
        );
    }

    @Bean
    public PersonApplicationServices personApplicationServices() {
        return new PersonApplicationServices(
            aPersistenceConfig.jdbcPersonRepository(),
            domainServiceConfig.personProfileService(),
            domainServiceConfig.personCustomFieldService(),
            domainServiceConfig.personPermissionService(),
            domainServiceConfig.personValidationService(),
            aKafkaConfig.notificationPublisher(),
            serviceConfig.restProgramManagerService(),
            domainServiceConfig.customFieldServices(),
            aPersistenceConfig.jdbcGroupRepository()
        );
    }

    @Bean
    public ProgramManagerCustomFieldApplicationServices programManagerCustomFieldApplicationServices() {
        return new ProgramManagerCustomFieldApplicationServices(
            serviceConfig.restProgramManagerService(),
            aPersistenceConfig.jdbcProgramManagerCustomFieldRepository(),
            aPersistenceConfig.jdbcCustomFieldRepository(),
            domainServiceConfig.customFieldServices(),
            aKafkaConfig.notificationPublisher()
        );
    }

    @Bean
    public CustomFieldApplicationServices customFieldApplicationServices() {
        return new CustomFieldApplicationServices(
            aPersistenceConfig.jdbcCustomFieldRepository(),
            aKafkaConfig.notificationPublisher(),
            domainServiceConfig.customFieldServices()
        );
    }

    @Bean
    public GroupApplicationServices groupApplicationServices() {
        return new GroupApplicationServices(
            aKafkaConfig.notificationPublisher(),
            serviceConfig.restProgramManagerService(),
            aPersistenceConfig.jdbcGroupRepository()
        );
    }

    @Bean
    public DomainConfigurationApplicationService domainConfigurationApplicationService() {
        return new DomainConfigurationApplicationService(
            aKafkaConfig.notificationPublisher(),
            aPersistenceConfig.jdbcDomainConfigurationRepository()
        );
    }

    @Bean
    public ProgramMngrDomainConfigurationApplicationService programMngrDomainConfigurationApplicationService() {
        return new ProgramMngrDomainConfigurationApplicationService(
            aKafkaConfig.notificationPublisher(),
            aPersistenceConfig.jdbcProgramMngrDomainConfigurationRepository(),
            aPersistenceConfig.jdbcDomainConfigurationRepository()
        );
    }

    @Bean
    public GroupDomainConfigurationApplicationService groupDomainConfigurationApplicationService() {
        return new GroupDomainConfigurationApplicationService(
            aKafkaConfig.notificationPublisher(),
            aPersistenceConfig.jdbcProgramMngrDomainConfigurationRepository(),
            aPersistenceConfig.jdbcGroupDomainConfigurationRepository(),
            aPersistenceConfig.jdbcDomainConfigurationRepository()
        );
    }

    @Bean
    public PersonPermissionApplicationService personPermissionApplicationService() {
        return new PersonPermissionApplicationService(
            aPersistenceConfig.jdbcPersonPermissionRepository(),
            aPersistenceConfig.jdbcGroupPermissionRepository(),
            serviceConfig.restProgramManagerService(),
            aPersistenceConfig.jdbcGroupRepository(),
            aPersistenceConfig.jdbcPersonRepository(),
            aKafkaConfig.notificationPublisher()
        );
    }

    @Bean
    public GroupPermissionApplicationService groupPermissionApplicationService() {
        return new GroupPermissionApplicationService(
            aPersistenceConfig.jdbcGroupPermissionRepository(),
            serviceConfig.restProgramManagerService(),
            aPersistenceConfig.jdbcGroupRepository(),
            aKafkaConfig.notificationPublisher()
        );
    }
}
