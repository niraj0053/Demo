package com.integra.customermgmt.config.domain.model;

import com.integra.customermgmt.config.infrastructure.persistence.PersistenceConfig;
import com.integra.customermgmt.domain.model.DomainConfiguration.GroupConfiguration.GroupDomainConfigurationService;
import com.integra.customermgmt.domain.model.KYC.CustomFieldServices;
import com.integra.customermgmt.domain.model.KYC.Person.PersonCustomFieldService;
import com.integra.customermgmt.domain.model.KYC.Person.PersonPermissionService;
import com.integra.customermgmt.domain.model.KYC.Person.PersonProfileService;
import com.integra.customermgmt.domain.model.KYC.Person.PersonValidationService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/**
 * DomainServiceConfig
 */
@Configuration
@Import({ PersistenceConfig.class })
public class DomainServiceConfig {

    @Autowired
    PersistenceConfig persistenceConfig;

    @Bean
    public CustomFieldServices customFieldServices() {
        return new CustomFieldServices(
                persistenceConfig.jdbcProgramManagerCustomFieldRepository());
    }

    // @Bean
    // public PersonService personService() {
    // return new PersonService(
    // persistenceConfig.jdbcPersonRepository(),
    // customFieldServices(),
    // persistenceConfig.jdbcGroupPermissionRepository(),
    // persistenceConfig.jdbcPersonPermissionRepository(),
    // groupDomainConfigurationService()

    // );
    // }

    @Bean
    public PersonCustomFieldService personCustomFieldService() {
        return new PersonCustomFieldService(
                persistenceConfig.jdbcPersonRepository(),
                customFieldServices());
    }

    @Bean
    public PersonPermissionService personPermissionService() {
        return new PersonPermissionService(
                persistenceConfig.jdbcPersonRepository(),
                persistenceConfig.jdbcGroupPermissionRepository(),
                persistenceConfig.jdbcPersonPermissionRepository(),
                groupDomainConfigurationService());
    }

    @Bean
    public PersonProfileService personProfileService() {
        return new PersonProfileService(persistenceConfig.jdbcPersonRepository());
    }

    @Bean
    public PersonValidationService personValidationService() {
        return new PersonValidationService(persistenceConfig.jdbcPersonRepository());
    }

    @Bean
    public GroupDomainConfigurationService groupDomainConfigurationService() {
        return new GroupDomainConfigurationService(
                persistenceConfig.jdbcGroupDomainConfigurationRepository());
    }

}
