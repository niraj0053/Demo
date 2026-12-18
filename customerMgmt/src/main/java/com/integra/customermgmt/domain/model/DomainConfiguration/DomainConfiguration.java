package com.integra.customermgmt.domain.model.DomainConfiguration;

import com.integra.common.domain.model.Entity;
import com.integra.common.domain.model.ResultWithDomainEvent;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;

public class DomainConfiguration extends Entity {

    private DomainConfigurationId domainConfigurationId;
    private KycConfiguration kycConfiguration;
    private Boolean personBrokerIdRequired;

    protected DomainConfiguration(
        DomainConfigurationId domainConfigurationId,
        KycConfiguration kycConfiguration,
        Boolean personBrokerIdRequired
    ) {
        super();
        this.setDomainConfigurationId(domainConfigurationId);
        this.setKycConfiguration(kycConfiguration);
        this.setPersonBrokerIdRequired(personBrokerIdRequired);
    }

    public static ResultWithDomainEvent<
        DomainConfiguration,
        DomainConfigurationAdded
    > addDomainConfiguration(
        DomainConfigurationId aDomainConfigurationId,
        KycConfiguration aKycConfiguration,
        Boolean personBrokerIdRequired
    ) {
        DomainConfiguration aDomainConfiguration = new DomainConfiguration(
            aDomainConfigurationId,
            aKycConfiguration,
            personBrokerIdRequired
        );
        return new ResultWithDomainEvent<>(
            aDomainConfiguration,
            new DomainConfigurationAdded(aDomainConfiguration)
        );
    }

    public DomainKycConfigurationChanged changeDomainKycConfiguration(
        KycConfiguration aKycConfiguration,
        Boolean personBrokerIdRequired
    ) {
        this.setKycConfiguration(aKycConfiguration);
        this.setPersonBrokerIdRequired(personBrokerIdRequired);
        return new DomainKycConfigurationChanged(
            new DomainConfiguration(
                this.domainConfigurationId,
                this.kycConfiguration,
                this.personBrokerIdRequired
            )
        );
    }

    public DomainConfigurationId domainConfigurationId() {
        return this.domainConfigurationId;
    }

    public KycConfiguration kycConfiguration() {
        return this.kycConfiguration;
    }

    public Boolean personBrokerIdRequired() {
        return this.personBrokerIdRequired;
    }

    private void setDomainConfigurationId(
        DomainConfigurationId domainConfigurationId
    ) {
        this.assertArgumentNotNull(
                domainConfigurationId,
                DefinedErrorCodes.ErrorCodes.DOMAIN_CONFIGURATION_ID_REQUIRED.toString()
            );
        this.domainConfigurationId = domainConfigurationId;
    }

    private void setKycConfiguration(KycConfiguration kycConfiguration) {
        this.assertArgumentNotNull(
                kycConfiguration,
                DefinedErrorCodes.ErrorCodes.KYC_CONFIGURATION_REQUIRED.toString()
            );
        this.kycConfiguration = kycConfiguration;
    }

    private void setPersonBrokerIdRequired(Boolean allowed) {
        this.assertArgumentNotNull(
                allowed,
                DefinedErrorCodes.ErrorCodes.PERSON_BROKER_ID_REQUIRED.toString()
            );
        this.personBrokerIdRequired = allowed;
    }
}
