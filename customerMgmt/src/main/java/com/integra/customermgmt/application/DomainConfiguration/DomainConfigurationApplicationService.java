package com.integra.customermgmt.application.DomainConfiguration;

import com.integra.common.AssertionConcern;
import com.integra.common.domain.model.ResultWithDomainEvent;
import com.integra.common.notification.NotificationPublisher;
import com.integra.customermgmt.application.DomainConfiguration.commands.AddDomainConfigurationCommand;
import com.integra.customermgmt.application.DomainConfiguration.commands.ChangeKycDomainConfigurationCommand;
import com.integra.customermgmt.domain.model.DomainConfiguration.DomainConfiguration;
import com.integra.customermgmt.domain.model.DomainConfiguration.DomainConfigurationAdded;
import com.integra.customermgmt.domain.model.DomainConfiguration.DomainConfigurationId;
import com.integra.customermgmt.domain.model.DomainConfiguration.DomainConfigurationRepository;
import com.integra.customermgmt.domain.model.DomainConfiguration.DomainKycConfigurationChanged;
import com.integra.customermgmt.domain.model.DomainConfiguration.KycConfiguration;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;
import org.springframework.transaction.annotation.Transactional;

public class DomainConfigurationApplicationService extends AssertionConcern {

    private NotificationPublisher notificationPublisher;
    private DomainConfigurationRepository domainConfigurationRepository;

    public DomainConfigurationApplicationService(
        NotificationPublisher notificationPublisher,
        DomainConfigurationRepository domainConfigurationRepository
    ) {
        super();
        this.notificationPublisher = notificationPublisher;
        this.domainConfigurationRepository = domainConfigurationRepository;
    }

    @Transactional
    public void addDomainConfiguration(AddDomainConfigurationCommand command) {
        DomainConfigurationId domainConfigurationId = new DomainConfigurationId(
            DomainConfiguration.class.getName()
        );
        Boolean isDomainConfigExists = domainConfigurationRepository.isExists(
            domainConfigurationId.id()
        );
        this.assertElementNotExists(
                isDomainConfigExists,
                DefinedErrorCodes.ErrorCodes.DOMAIN_CONFIG_ALREADY_EXISTS.toString()
            );

        KycConfiguration kycConfiguration = new KycConfiguration(
            command.kycEnabled,
            command.minimalKycEnabled,
            command.fullKycEnabled
        );

        ResultWithDomainEvent<
            DomainConfiguration,
            DomainConfigurationAdded
        > rwe = DomainConfiguration.addDomainConfiguration(
            domainConfigurationId,
            kycConfiguration,
            command.personBrokerIdRequired
        );

        domainConfigurationRepository.save(rwe.result);
        notificationPublisher.publish(rwe.event, command);
    }

    @Transactional
    public void changeKycDomainConfiguration(
        ChangeKycDomainConfigurationCommand command
    ) {
        Boolean isDomianConfigExists = domainConfigurationRepository.isExists(
            DomainConfiguration.class.getName()
        );
        assertElementExists(
            isDomianConfigExists,
            DefinedErrorCodes.ErrorCodes.DOMAIN_CONFIG_NOT_EXISTS.toString()
        );

        KycConfiguration kycConfiguration = new KycConfiguration(
            command.kycEnabled,
            command.minimalKycEnabled,
            command.fullKycEnabled
        );

        DomainConfiguration domainConfig =
            domainConfigurationRepository.findKycConfiguration(
                DomainConfiguration.class.getName()
            );

        DomainKycConfigurationChanged event =
            domainConfig.changeDomainKycConfiguration(
                kycConfiguration,
                domainConfig.personBrokerIdRequired()
            );

        domainConfigurationRepository.save(domainConfig);
        notificationPublisher.publish(event, command);
    }

    @Transactional
    public Boolean isDomainConfigurationPresent() {
        DomainConfigurationId configurationId = new DomainConfigurationId(
            DomainConfiguration.class.getName()
        );

        Boolean isDomianConfigExists = domainConfigurationRepository.isExists(
            configurationId.id()
        );

        return isDomianConfigExists;
    }
}
