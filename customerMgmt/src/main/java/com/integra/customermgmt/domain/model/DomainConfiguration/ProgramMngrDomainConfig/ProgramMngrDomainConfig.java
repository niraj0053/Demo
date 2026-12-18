package com.integra.customermgmt.domain.model.DomainConfiguration.ProgramMngrDomainConfig;

import com.integra.common.domain.model.Entity;
import com.integra.common.domain.model.ResultWithDomainEvent;
import com.integra.customermgmt.domain.model.DomainConfiguration.KycConfiguration;
import com.integra.customermgmt.domain.model.KYC.Person.Device.valueObject.ThirdPartyDeviceMapperType;
import com.integra.customermgmt.domain.model.ProgramManagerId;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@ToString
@EqualsAndHashCode
public class ProgramMngrDomainConfig extends Entity {

    private ProgramManagerId programManagerId;
    private KycConfiguration kycConfiguration;
    private boolean personBrokerIdRequired;
    private boolean thirdPartyDeviceMapperEnabled;
    private ThirdPartyDeviceMapperType thridPartyDeviceMapperType;

    protected ProgramMngrDomainConfig(
        ProgramManagerId programManagerId,
        KycConfiguration kycConfiguration,
        boolean personBrokerIdRequired,
        boolean thirdPartyDeviceMapperEnabled,
        ThirdPartyDeviceMapperType deviceIdGeneratorType
    ) {
        super();
        this.setProgramManagerId(programManagerId);
        this.setKycConfiguration(kycConfiguration);
        this.setPersonBrokerIdRequired(personBrokerIdRequired);
        this.setThirdPartyDeviceMapperEnabled(thirdPartyDeviceMapperEnabled);
        this.setThridPartyDeviceMapperType(deviceIdGeneratorType);
    }

    public static ResultWithDomainEvent<
        ProgramMngrDomainConfig,
        ProgramMngrDomainConfigAdded
    > addProgramMngrDomainConfiguration(
        ProgramManagerId aProgramManagerId,
        KycConfiguration aKycConfiguration,
        Boolean personBrokerIdRequired
    ) {
        ProgramMngrDomainConfig aProgramMngrDomainConfiguration =
            new ProgramMngrDomainConfig(
                aProgramManagerId,
                aKycConfiguration,
                personBrokerIdRequired,
                false,
                ThirdPartyDeviceMapperType.defaultDeviceIdProvider()
            );

        return new ResultWithDomainEvent<
            ProgramMngrDomainConfig,
            ProgramMngrDomainConfigAdded
        >(
            aProgramMngrDomainConfiguration,
            new ProgramMngrDomainConfigAdded(
                new ProgramMngrDomainConfig(
                    aProgramManagerId,
                    aKycConfiguration,
                    personBrokerIdRequired,
                    false,
                    ThirdPartyDeviceMapperType.defaultDeviceIdProvider()
                )
            )
        );
    }

    public ProgramMngrDomainKycConfigChanged changeProgramMngrDomainKycConfiguration(
        KycConfiguration aKycConfiguration,
        Boolean personBrokerIdRequired,
        Boolean thridPartyDeviceMapperEnabled,
        ThirdPartyDeviceMapperType aDeviceIdGeneratorType
    ) {
        this.setKycConfiguration(aKycConfiguration);
        this.setThirdPartyDeviceMapperEnabled(thridPartyDeviceMapperEnabled);
        this.setThridPartyDeviceMapperType(aDeviceIdGeneratorType);
        return new ProgramMngrDomainKycConfigChanged(
            new ProgramMngrDomainConfig(
                this.programManagerId,
                this.kycConfiguration,
                this.personBrokerIdRequired,
                this.thirdPartyDeviceMapperEnabled,
                this.thridPartyDeviceMapperType
            )
        );
    }

    public ProgramManagerId programManagerId() {
        return this.programManagerId;
    }

    public KycConfiguration kycConfiguration() {
        return this.kycConfiguration;
    }

    public boolean personBrokerIdRequired() {
        return this.personBrokerIdRequired;
    }

    public ThirdPartyDeviceMapperType deviceIdGeneratorType() {
        return this.thridPartyDeviceMapperType;
    }

    public boolean thirdPartyDeviceMapperEnabled() {
        return this.thirdPartyDeviceMapperEnabled;
    }

  

    private void setProgramManagerId(ProgramManagerId programManagerId) {
        this.assertArgumentNotNull(
                programManagerId,
                DefinedErrorCodes.ErrorCodes.PROGRAM_MANAGER_ID_REQUIRED.toString()
            );
        this.programManagerId = programManagerId;
    }

    private void setKycConfiguration(KycConfiguration kycConfiguration) {
        this.assertArgumentNotNull(
                kycConfiguration,
                DefinedErrorCodes.ErrorCodes.KYC_CONFIGURATION_REQUIRED.toString()
            );
        this.kycConfiguration = kycConfiguration;
    }

    private void setPersonBrokerIdRequired(boolean personBrokerIdRequired) {
        this.assertArgumentNotNull(
                personBrokerIdRequired,
                DefinedErrorCodes.ErrorCodes.PERSON_BROKER_ID_REQUIRED.toString()
            );
        this.personBrokerIdRequired = personBrokerIdRequired;
    }

    private void setThirdPartyDeviceMapperEnabled(boolean thridPartyDeviceMapperEnabled) {
        this.thirdPartyDeviceMapperEnabled = thridPartyDeviceMapperEnabled;
    }

    private void setThridPartyDeviceMapperType(ThirdPartyDeviceMapperType aDeviceIdGeneratorType) {
        this.assertArgumentNotNull(
                aDeviceIdGeneratorType,
                DefinedErrorCodes.ErrorCodes.DEVICE_ID_PROVIDER_REQUIRED.toString()
            );
        this.thridPartyDeviceMapperType = aDeviceIdGeneratorType;
    }
}
