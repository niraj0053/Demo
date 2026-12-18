package com.integra.customermgmt.application.DomainConfiguration.GroupDomainConfiguration;

import com.integra.common.AssertionConcern;
import com.integra.common.domain.model.ResultWithDomainEvent;
import com.integra.common.notification.NotificationPublisher;
import com.integra.customermgmt.application.DomainConfiguration.GroupDomainConfiguration.commands.AddGroupDomainConfigurationCommand;
import com.integra.customermgmt.application.DomainConfiguration.GroupDomainConfiguration.commands.ChangeGroupKycDomainConfigurationCommand;
import com.integra.customermgmt.application.DomainConfiguration.GroupDomainConfiguration.commands.PersonBrokerIdDisableCommand;
import com.integra.customermgmt.application.DomainConfiguration.GroupDomainConfiguration.commands.PersonBrokerIdEnableCommand;
import com.integra.customermgmt.domain.model.DomainConfiguration.DomainConfiguration;
import com.integra.customermgmt.domain.model.DomainConfiguration.DomainConfigurationRepository;
import com.integra.customermgmt.domain.model.DomainConfiguration.GroupConfiguration.GroupDomainConfigAdded;
import com.integra.customermgmt.domain.model.DomainConfiguration.GroupConfiguration.GroupDomainConfiguration;
import com.integra.customermgmt.domain.model.DomainConfiguration.GroupConfiguration.GroupDomainConfigurationRepository;
import com.integra.customermgmt.domain.model.DomainConfiguration.GroupConfiguration.GroupDomainKycConfigChanged;
import com.integra.customermgmt.domain.model.DomainConfiguration.GroupConfiguration.PersonBrokerIdGroupDomainConfDisabled;
import com.integra.customermgmt.domain.model.DomainConfiguration.GroupConfiguration.PersonBrokerIdGroupDomainConfEnabled;
import com.integra.customermgmt.domain.model.DomainConfiguration.KycConfiguration;
import com.integra.customermgmt.domain.model.DomainConfiguration.ProgramMngrDomainConfig.ProgramMngrDomainConfig;
import com.integra.customermgmt.domain.model.DomainConfiguration.ProgramMngrDomainConfig.ProgramMngrDomainConfigurationRepository;
import com.integra.customermgmt.domain.model.Group.GroupId;
import com.integra.customermgmt.domain.model.ProgramManagerId;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;

import org.springframework.transaction.annotation.Transactional;

public class GroupDomainConfigurationApplicationService
                extends AssertionConcern {

        private NotificationPublisher notificationPublisher;
        private ProgramMngrDomainConfigurationRepository programMngrDomainConfigurationRepository;
        private GroupDomainConfigurationRepository groupDomainConfigurationRepository;
        private DomainConfigurationRepository domainConfigurationRepository;

        public GroupDomainConfigurationApplicationService(
                        NotificationPublisher notificationPublisher,
                        ProgramMngrDomainConfigurationRepository programMngrDomainConfigurationRepository,
                        GroupDomainConfigurationRepository groupDomainConfigurationRepository,
                        DomainConfigurationRepository domainConfigurationRepository) {
                super();
                this.notificationPublisher = notificationPublisher;
                this.programMngrDomainConfigurationRepository = programMngrDomainConfigurationRepository;
                this.groupDomainConfigurationRepository = groupDomainConfigurationRepository;
                this.domainConfigurationRepository = domainConfigurationRepository;
        }

        @Transactional
        public void addGroupDomainConfiguration(
                        AddGroupDomainConfigurationCommand command) {
                ProgramManagerId programManagerId = new ProgramManagerId(
                                command.programManagerId);
                Boolean isProgramMngrConfigExists = programMngrDomainConfigurationRepository.isExistsByProgramMngrId(
                                programManagerId.id());
                assertElementExists(
                                isProgramMngrConfigExists,
                                DefinedErrorCodes.ErrorCodes.PM_DOMAIN_CONFIG_NOT_PRESENT.toString());

                GroupId groupId = new GroupId(command.groupId);
                Boolean isGroupConfigExists = groupDomainConfigurationRepository.isExistsByGroupIdAndProgramMngrId(
                                programManagerId.id(),
                                groupId.id());
                assertElementNotExists(
                                isGroupConfigExists,
                                DefinedErrorCodes.ErrorCodes.GROUP_DOMAIN_CONFIG_ALREADY_PRESENT.toString());

                ProgramMngrDomainConfig programMngrConfig = programMngrDomainConfigurationRepository
                                .findKycConfigurationByProgramMngrId(
                                                programManagerId.id());

                KycConfiguration aKycConfiguration = new KycConfiguration(
                                programMngrConfig.kycConfiguration().kycEnabled(),
                                programMngrConfig.kycConfiguration().minimalKycEnabled(),
                                programMngrConfig.kycConfiguration().fullKycEnabled());

                Boolean personBrokerIdRequired = programMngrConfig.personBrokerIdRequired();

                ResultWithDomainEvent<GroupDomainConfiguration, GroupDomainConfigAdded> rwe = GroupDomainConfiguration
                                .add(
                                                programManagerId,
                                                groupId,
                                                aKycConfiguration,
                                                personBrokerIdRequired);

                groupDomainConfigurationRepository.save(rwe.result);
                notificationPublisher.publish(rwe.event, command);
        }

        @Transactional
        public void changeGroupKycDomainConfiguration(
                        ChangeGroupKycDomainConfigurationCommand command) {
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

                GroupId groupId = new GroupId(command.groupId);
                Boolean isGroupConfigExists = groupDomainConfigurationRepository.isExistsByGroupIdAndProgramMngrId(
                                programManagerId.id(),
                                groupId.id());
                assertElementExists(
                                isGroupConfigExists,
                                DefinedErrorCodes.ErrorCodes.GROUP_DOMAIN_CONFIG_NOT_PRESENT.toString());

                KycConfiguration kycConfiguration = new KycConfiguration(
                                command.kycEnabled,
                                command.minimalKycEnabled,
                                command.fullKycEnabled);

                GroupDomainConfiguration groupDomainConfiguration = groupDomainConfigurationRepository
                                .findConfigurationByGroupIdAndProgramMngrId(
                                                programManagerId.id(),
                                                groupId.id());

                GroupDomainKycConfigChanged event = groupDomainConfiguration.changeKycConfiguration(
                                kycConfiguration);

                groupDomainConfigurationRepository.save(groupDomainConfiguration);
                notificationPublisher.publish(event, command);
        }

        @Transactional
        public void disablePersonBrokerId(PersonBrokerIdDisableCommand command) {
                ProgramManagerId programManagerId = new ProgramManagerId(
                                command.programManagerId);
                Boolean isProgramMngrConfigExists = programMngrDomainConfigurationRepository.isExistsByProgramMngrId(
                                programManagerId.id());
                assertElementExists(
                                isProgramMngrConfigExists,
                                DefinedErrorCodes.ErrorCodes.PM_DOMAIN_CONFIG_NOT_PRESENT.toString());

                GroupId groupId = new GroupId(command.groupId);
                Boolean isGroupConfigExists = groupDomainConfigurationRepository.isExistsByGroupIdAndProgramMngrId(
                                programManagerId.id(),
                                groupId.id());
                assertElementExists(
                                isGroupConfigExists,
                                DefinedErrorCodes.ErrorCodes.GROUP_DOMAIN_CONFIG_NOT_PRESENT.toString());

                GroupDomainConfiguration groupDomainConfiguration = groupDomainConfigurationRepository
                                .findConfigurationByGroupIdAndProgramMngrId(
                                                programManagerId.id(),
                                                groupId.id());
                PersonBrokerIdGroupDomainConfDisabled event = groupDomainConfiguration
                                .disablePersonBrokerId();

                groupDomainConfigurationRepository.save(groupDomainConfiguration);
                notificationPublisher.publish(event, command);
        }

        @Transactional
        public void enablePersonBrokerId(PersonBrokerIdEnableCommand command) {
                ProgramManagerId programManagerId = new ProgramManagerId(
                                command.programManagerId);
                Boolean isProgramMngrConfigExists = programMngrDomainConfigurationRepository.isExistsByProgramMngrId(
                                programManagerId.id());
                assertElementExists(
                                isProgramMngrConfigExists,
                                DefinedErrorCodes.ErrorCodes.PM_DOMAIN_CONFIG_NOT_PRESENT.toString());

                GroupId groupId = new GroupId(command.groupId);
                Boolean isGroupConfigExists = groupDomainConfigurationRepository.isExistsByGroupIdAndProgramMngrId(
                                programManagerId.id(),
                                groupId.id());
                assertElementExists(
                                isGroupConfigExists,
                                DefinedErrorCodes.ErrorCodes.GROUP_DOMAIN_CONFIG_NOT_PRESENT.toString());

                GroupDomainConfiguration groupDomainConfiguration = groupDomainConfigurationRepository
                                .findConfigurationByGroupIdAndProgramMngrId(
                                                programManagerId.id(),
                                                groupId.id());

                PersonBrokerIdGroupDomainConfEnabled event = groupDomainConfiguration
                                .enablePersonBrokerId();

                groupDomainConfigurationRepository.save(groupDomainConfiguration);
                notificationPublisher.publish(event, command);
        }
        
        
}
