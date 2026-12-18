package com.integra.customermgmt.application.DomainConfiguration.ProgramManagerDomainConfiguration;

import com.integra.common.AssertionConcern;
import com.integra.common.domain.model.ResultWithDomainEvent;
import com.integra.common.notification.NotificationPublisher;
import com.integra.customermgmt.application.DomainConfiguration.ProgramManagerDomainConfiguration.commands.AddProgramMngrDomainConfigurationCommand;
import com.integra.customermgmt.application.DomainConfiguration.ProgramManagerDomainConfiguration.commands.ChangeProgramMngrKycDomainConfigCommand;
import com.integra.customermgmt.domain.model.DomainConfiguration.DomainConfiguration;
import com.integra.customermgmt.domain.model.DomainConfiguration.DomainConfigurationRepository;
import com.integra.customermgmt.domain.model.DomainConfiguration.KycConfiguration;
import com.integra.customermgmt.domain.model.DomainConfiguration.ProgramMngrDomainConfig.ProgramMngrDomainConfig;
import com.integra.customermgmt.domain.model.DomainConfiguration.ProgramMngrDomainConfig.ProgramMngrDomainConfigAdded;
import com.integra.customermgmt.domain.model.DomainConfiguration.ProgramMngrDomainConfig.ProgramMngrDomainConfigurationRepository;
import com.integra.customermgmt.domain.model.DomainConfiguration.ProgramMngrDomainConfig.ProgramMngrDomainKycConfigChanged;
import com.integra.customermgmt.domain.model.KYC.Person.Device.valueObject.ThirdPartyDeviceMapperType;
import com.integra.customermgmt.domain.model.ProgramManagerId;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;

import org.springframework.transaction.annotation.Transactional;

public class ProgramMngrDomainConfigurationApplicationService
        extends AssertionConcern {

    private NotificationPublisher notificationPublisher;
    private ProgramMngrDomainConfigurationRepository programMngrDomainConfigurationRepository;
    private DomainConfigurationRepository domainConfigurationRepository;

    public ProgramMngrDomainConfigurationApplicationService(
            NotificationPublisher notificationPublisher,
            ProgramMngrDomainConfigurationRepository programMngrDomainConfigurationRepository,
            DomainConfigurationRepository domainConfigurationRepository) {
        super();
        this.notificationPublisher = notificationPublisher;
        this.programMngrDomainConfigurationRepository = programMngrDomainConfigurationRepository;
        this.domainConfigurationRepository = domainConfigurationRepository;
    }

    @Transactional
    public void addProgramMngrDomainConfiguration(
            AddProgramMngrDomainConfigurationCommand command) {
        ProgramManagerId programManagerId = new ProgramManagerId(
                command.programManagerId);

        Boolean isProgramMngrConfigExists = programMngrDomainConfigurationRepository.isExistsByProgramMngrId(
                programManagerId.id());
        this.assertElementNotExists(
                isProgramMngrConfigExists,
                DefinedErrorCodes.ErrorCodes.PM_DOMAIN_CONFIG_ALREADY_PRESENT.toString());

        Boolean isDomianConfigExists = domainConfigurationRepository.isExists(
                DomainConfiguration.class.getName());
        this.assertElementExists(
                isDomianConfigExists,
                DefinedErrorCodes.ErrorCodes.DOMAIN_CONFIG_NOT_EXISTS.toString());

        DomainConfiguration kycConfiguration = domainConfigurationRepository.findKycConfiguration(
                DomainConfiguration.class.getName());

        Boolean personBrokerIdRequired = kycConfiguration.personBrokerIdRequired();

        KycConfiguration aKycConfiguration = new KycConfiguration(
                kycConfiguration.kycConfiguration().kycEnabled(),
                kycConfiguration.kycConfiguration().minimalKycEnabled(),
                kycConfiguration.kycConfiguration().fullKycEnabled());

        ResultWithDomainEvent<ProgramMngrDomainConfig, ProgramMngrDomainConfigAdded> rwe = ProgramMngrDomainConfig
                .addProgramMngrDomainConfiguration(
                        programManagerId,
                        aKycConfiguration,
                        personBrokerIdRequired);

        programMngrDomainConfigurationRepository.save(rwe.result);
        notificationPublisher.publish(rwe.event, command);
    }

    @Transactional
    public void changeProgramMngrKycDomainConfiguration(
            ChangeProgramMngrKycDomainConfigCommand command) {
        Boolean isDomianConfigExists = domainConfigurationRepository.isExists(
                DomainConfiguration.class.getName());
        assertElementExists(
                isDomianConfigExists,
                DefinedErrorCodes.ErrorCodes.DOMAIN_CONFIG_NOT_EXISTS.toString());

        ProgramManagerId programManagerId = new ProgramManagerId(
                command.programManagerId);
        Boolean isProgramMngrConfigExists = programMngrDomainConfigurationRepository.isExistsByProgramMngrId(
                programManagerId.id());
        assertElementExists(
                isProgramMngrConfigExists,
                DefinedErrorCodes.ErrorCodes.PM_DOMAIN_CONFIG_NOT_PRESENT.toString());

        KycConfiguration kycConfiguration = new KycConfiguration(
                command.kycEnabled,
                command.minimalKycEnabled,
                command.fullKycEnabled);

        ProgramMngrDomainConfig programMngrDomainConfig = programMngrDomainConfigurationRepository
                .findKycConfigurationByProgramMngrId(
                        programManagerId.id());

        ThirdPartyDeviceMapperType thridPartyDeviceMapperType = new ThirdPartyDeviceMapperType(
            ThirdPartyDeviceMapperType.Provider.valueOf(command.thridPartyDeviceMapperType.toUpperCase())
        );

        ProgramMngrDomainKycConfigChanged event = programMngrDomainConfig.changeProgramMngrDomainKycConfiguration(
                kycConfiguration,
                programMngrDomainConfig.personBrokerIdRequired(),
                command.thridPartyDeviceMapperEnabled,
                thridPartyDeviceMapperType);

        programMngrDomainConfigurationRepository.save(programMngrDomainConfig);
        notificationPublisher.publish(event, command);
    }
}