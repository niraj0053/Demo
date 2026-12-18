package com.integra.customermgmt.domain.model.DomainConfiguration;

public interface DomainConfigurationRepository {

	public void save(DomainConfiguration domainConfiguration);

	public Boolean isExists(String domainConfigurationId);

	public DomainConfiguration findKycConfiguration(String domainConfigurationId);
}
