package com.integra.customermgmt.domain.model.KYC.Person;

import com.integra.common.AssertionConcern;
import com.integra.customermgmt.domain.model.BrokerId;
import com.integra.customermgmt.domain.model.DomainConfiguration.GroupConfiguration.GroupDomainConfigurationService;
import com.integra.customermgmt.domain.model.Group.GroupId;
import com.integra.customermgmt.domain.model.Permission.groupPermission.GroupPermission;
import com.integra.customermgmt.domain.model.Permission.groupPermission.GroupPermissionRepository;
import com.integra.customermgmt.domain.model.Permission.personPermission.PersonPermission;
import com.integra.customermgmt.domain.model.Permission.personPermission.PersonPermissionRepository;
import com.integra.customermgmt.domain.model.ProgramManagerId;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;

public class PersonPermissionService extends AssertionConcern {

    private final PersonRepository personRepository;
    private final GroupPermissionRepository groupPermissionRepository;
    private final PersonPermissionRepository personPermissionRepository;
    private final GroupDomainConfigurationService groupDomainConfigurationService;

    public PersonPermissionService(
            PersonRepository personRepository,
            GroupPermissionRepository groupPermissionRepository,
            PersonPermissionRepository personPermissionRepository,
            GroupDomainConfigurationService groupDomainConfigurationService) {
        this.personRepository = personRepository;
        this.groupPermissionRepository = groupPermissionRepository;
        this.personPermissionRepository = personPermissionRepository;
        this.groupDomainConfigurationService = groupDomainConfigurationService;
    }

    public void validateBrokerIdRequirement(
            BrokerId brokerId,
            Boolean isBrokerIdRequired) {

        boolean isBrokerIdProvided =
                brokerId != null &&
                brokerId.id() != null &&
                !brokerId.id().trim().isEmpty();

        if (Boolean.TRUE.equals(isBrokerIdRequired) && !isBrokerIdProvided) {
            this.assertArgumentFalse(
                    true,
                    DefinedErrorCodes.ErrorCodes.BROKER_ID_IS_REQUIRED.toString());
        }

        if (Boolean.FALSE.equals(isBrokerIdRequired) && isBrokerIdProvided) {
            this.assertArgumentFalse(
                    true,
                    DefinedErrorCodes.ErrorCodes.BROKER_ID_NOT_REQUIRED.toString());
        }
    }

    public void assertBrokerCanRegisterPerson(
            ProgramManagerId programManagerId,
            BrokerId brokerId,
            GroupId groupId) {

        boolean isBrokerIdRequired = groupDomainConfigurationService
                .isPersonBrokerIdRequiredConfigured(programManagerId.id(), groupId.id());

        validateBrokerIdRequirement(brokerId, isBrokerIdRequired);

        if (!isBrokerIdRequired) {
            return;
        }

        assertBrokerExists(programManagerId, brokerId);

        Person broker = fetchBrokerDetails(programManagerId, brokerId);

        assertGroupAllowsPersonRegistration(broker);
        assertPersonHasPermissionToRegister(broker);
    }

    private void assertBrokerExists(
            ProgramManagerId programManagerId,
            BrokerId brokerId) {

        boolean exists = personRepository.existsByProgramManagerIdAndPersonId(
                programManagerId.id(),
                brokerId.id());

        this.assertElementExists(
                exists,
                DefinedErrorCodes.ErrorCodes.BROKER_ID_NOT_EXISTS.toString());
    }

    private Person fetchBrokerDetails(
            ProgramManagerId programManagerId,
            BrokerId brokerId) {

        return personRepository.getPersonByPersonIDAndProgramManagerId(
                brokerId.id(),
                programManagerId.id());
    }

    private void assertGroupAllowsPersonRegistration(Person broker) {
        Boolean isGroupPermissionExists = groupPermissionRepository.isPermissionExists(
                broker.programManagerId().id(),
                broker.groupId().id());

        this.assertElementExists(
                isGroupPermissionExists,
                DefinedErrorCodes.ErrorCodes.GROUP_PERMISSION_NOT_EXISTS.toString());

        GroupPermission groupPermission = groupPermissionRepository.findByProgramManagerIdAndGroupId(
                broker.programManagerId().id(),
                broker.groupId().id());

        this.assertArgumentTrue(
                groupPermission.isPersonRegistrationAllowed(),
                DefinedErrorCodes.ErrorCodes.PERSON_REGISTRATION_NOT_ALLOWED_IN_THIS_GROUP.toString());
    }

    private void assertPersonHasPermissionToRegister(Person broker) {
        Boolean isPersonPermissionExists = personPermissionRepository.isPermissionExists(
                broker.programManagerId().id(),
                broker.groupId().id(),
                broker.personID().id());

        this.assertElementExists(
                isPersonPermissionExists,
                DefinedErrorCodes.ErrorCodes.PERSON_PERMISSION_NOT_EXISTS.toString());

        PersonPermission personPermission =
                personPermissionRepository.findByProgramManagerIdAndGroupIdAndPersonId(
                        broker.programManagerId().id(),
                        broker.groupId().id(),
                        broker.personID().id());

        this.assertArgumentTrue(
                personPermission.isPersonRegisterAllowed(),
                DefinedErrorCodes.ErrorCodes.PERSON_REGISTRATION_NOT_ALLOWED_IN_THIS_BROKER_ID.toString());
    }
}
