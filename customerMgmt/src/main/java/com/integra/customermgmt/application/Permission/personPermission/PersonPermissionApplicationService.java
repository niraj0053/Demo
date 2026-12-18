package com.integra.customermgmt.application.Permission.personPermission;

import com.integra.common.AssertionConcern;
import com.integra.common.domain.model.ResultWithDomainEvent;
import com.integra.common.notification.NotificationPublisher;
import com.integra.customermgmt.application.Permission.personPermission.commands.AddPersonRegistrationPermissionCommand;
import com.integra.customermgmt.application.Permission.personPermission.commands.DisablePersonRegistrationPermissionCommand;
import com.integra.customermgmt.application.Permission.personPermission.commands.EnablePersonRegistrationPermissionCommand;
import com.integra.customermgmt.domain.model.Group.GroupId;
import com.integra.customermgmt.domain.model.Group.GroupRepository;
import com.integra.customermgmt.domain.model.KYC.Person.PersonID;
import com.integra.customermgmt.domain.model.KYC.Person.PersonRepository;
import com.integra.customermgmt.domain.model.Permission.groupPermission.GroupPermission;
import com.integra.customermgmt.domain.model.Permission.groupPermission.GroupPermissionRepository;
import com.integra.customermgmt.domain.model.Permission.personPermission.PersonPermission;
import com.integra.customermgmt.domain.model.Permission.personPermission.PersonPermissionRepository;
import com.integra.customermgmt.domain.model.Permission.personPermission.PersonRegistrationPermissionAdded;
import com.integra.customermgmt.domain.model.Permission.personPermission.PersonRegistrationPermissionDisabled;
import com.integra.customermgmt.domain.model.Permission.personPermission.PersonRegistrationPermissionEnabled;
import com.integra.customermgmt.domain.model.ProgramManagerId;
import com.integra.customermgmt.domain.model.ProgramManagerService;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;
import org.springframework.transaction.annotation.Transactional;

public class PersonPermissionApplicationService extends AssertionConcern {

    private PersonPermissionRepository personPermissionRepository;
    private GroupPermissionRepository groupPermissionRepository;
    private ProgramManagerService programManagerService;
    private PersonRepository personRepository;
    private GroupRepository groupRepository;
    private NotificationPublisher notificationPublisher;

    public PersonPermissionApplicationService(
        PersonPermissionRepository personPermissionRepository,
        GroupPermissionRepository groupPermissionRepository,
        ProgramManagerService programManagerService,
        GroupRepository groupRepository,
        PersonRepository personRepository,
        NotificationPublisher notificationPublisher
    ) {
        this.personPermissionRepository = personPermissionRepository;
        this.groupPermissionRepository = groupPermissionRepository;
        this.programManagerService = programManagerService;
        this.groupRepository = groupRepository;
        this.personRepository = personRepository;
        this.notificationPublisher = notificationPublisher;
    }

    @Transactional
    public void add(AddPersonRegistrationPermissionCommand command) {
        ProgramManagerId programManagerId = new ProgramManagerId(
            command.programManagerId
        );

        Boolean isProgramManagerActive = programManagerService.isActive(
            programManagerId
        );
        this.assertActive(
                isProgramManagerActive,
                DefinedErrorCodes.ErrorCodes.PM_NOT_ACTIVE.toString()
            );

        GroupId groupId = new GroupId(command.groupId);

        Boolean groupExists = groupRepository.existsByGroupIdAndProgramMngrId(
            groupId,
            programManagerId
        );
        this.assertElementExists(
                groupExists,
                DefinedErrorCodes.ErrorCodes.GROUP_ID_NOT_EXISTS.toString()
            );

        PersonID personId = new PersonID(command.personId);

        Boolean personExists =
            personRepository.existsByProgramManagerIdAndPersonId(
                programManagerId.id(),
                personId.id()
            );

        this.assertElementExists(
                personExists,
                DefinedErrorCodes.ErrorCodes.PERSON_ID_NOT_EXISTS.toString()
            );

        Boolean isGroupPermissionExists =
            groupPermissionRepository.isPermissionExists(
                programManagerId.id(),
                groupId.id()
            );

        assertElementExists(
            isGroupPermissionExists,
            DefinedErrorCodes.ErrorCodes.GROUP_PERMISSION_NOT_EXISTS.toString()
        );

        Boolean isPersonPermissionExists =
            personPermissionRepository.isPermissionExists(
                programManagerId.id(),
                groupId.id(),
                personId.id()
            );

        this.assertElementNotExists(
                isPersonPermissionExists,
                DefinedErrorCodes.ErrorCodes.PERSON_PERMISSION_ALREADY_EXISTS.toString()
            );

        GroupPermission groupPermission =
            groupPermissionRepository.findByProgramManagerIdAndGroupId(
                programManagerId.id(),
                groupId.id()
            );

        ResultWithDomainEvent<
            PersonPermission,
            PersonRegistrationPermissionAdded
        > rwe = PersonPermission.addPersonPermission(
            programManagerId,
            groupId,
            personId,
            groupPermission
        );

        personPermissionRepository.save(rwe.result);
        notificationPublisher.publish(rwe.event, command);
    }

    @Transactional
    public void enablePersonRegistration(
        EnablePersonRegistrationPermissionCommand command
    ) {
        ProgramManagerId programManagerId = new ProgramManagerId(
            command.programManagerId
        );

        Boolean isProgramManagerActive = programManagerService.isActive(
            programManagerId
        );
        this.assertActive(
                isProgramManagerActive,
                DefinedErrorCodes.ErrorCodes.PM_NOT_ACTIVE.toString()
            );

        GroupId groupId = new GroupId(command.groupId);

        Boolean groupExists = groupRepository.existsByGroupIdAndProgramMngrId(
            groupId,
            programManagerId
        );
        this.assertElementExists(
                groupExists,
                DefinedErrorCodes.ErrorCodes.GROUP_ID_NOT_EXISTS.toString()
            );

        PersonID personId = new PersonID(command.personId);

        Boolean personExists =
            personRepository.existsByProgramManagerIdAndPersonId(
                programManagerId.id(),
                personId.id()
            );

        this.assertElementExists(
                personExists,
                DefinedErrorCodes.ErrorCodes.PERSON_ID_NOT_EXISTS.toString()
            );

        Boolean isGroupPermissionExists =
            groupPermissionRepository.isPermissionExists(
                programManagerId.id(),
                groupId.id()
            );

        assertElementExists(
            isGroupPermissionExists,
            DefinedErrorCodes.ErrorCodes.GROUP_PERMISSION_NOT_EXISTS.toString()
        );

        Boolean isPersonPermissionExists =
            personPermissionRepository.isPermissionExists(
                programManagerId.id(),
                groupId.id(),
                personId.id()
            );
        assertElementExists(
            isPersonPermissionExists,
            DefinedErrorCodes.ErrorCodes.PERSON_PERMISSION_NOT_EXISTS.toString()
        );

        PersonPermission personPermission =
            personPermissionRepository.findByProgramManagerIdAndGroupIdAndPersonId(
                programManagerId.id(),
                groupId.id(),
                personId.id()
            );

        PersonRegistrationPermissionEnabled event = personPermission.enable();
        personPermissionRepository.save(personPermission);
        notificationPublisher.publish(event, command);
    }

    @Transactional
    public void disablePersonRegistration(
        DisablePersonRegistrationPermissionCommand command
    ) {
        ProgramManagerId programManagerId = new ProgramManagerId(
            command.programManagerId
        );

        Boolean isProgramManagerActive = programManagerService.isActive(
            programManagerId
        );
        this.assertActive(
                isProgramManagerActive,
                DefinedErrorCodes.ErrorCodes.PM_NOT_ACTIVE.toString()
            );

        GroupId groupId = new GroupId(command.groupId);

        Boolean groupExists = groupRepository.existsByGroupIdAndProgramMngrId(
            groupId,
            programManagerId
        );
        this.assertElementExists(
                groupExists,
                DefinedErrorCodes.ErrorCodes.GROUP_ID_NOT_EXISTS.toString()
            );

        PersonID personId = new PersonID(command.personId);

        Boolean personExists =
            personRepository.existsByProgramManagerIdAndPersonId(
                programManagerId.id(),
                personId.id()
            );

        this.assertElementExists(
                personExists,
                DefinedErrorCodes.ErrorCodes.PERSON_ID_NOT_EXISTS.toString()
            );
        Boolean isGroupPermissionExists =
            groupPermissionRepository.isPermissionExists(
                programManagerId.id(),
                groupId.id()
            );

        assertElementExists(
            isGroupPermissionExists,
            DefinedErrorCodes.ErrorCodes.GROUP_PERMISSION_NOT_EXISTS.toString()
        );

        Boolean isPersonPermissionExists =
            personPermissionRepository.isPermissionExists(
                programManagerId.id(),
                groupId.id(),
                personId.id()
            );
        assertElementExists(
            isPersonPermissionExists,
            DefinedErrorCodes.ErrorCodes.PERSON_PERMISSION_NOT_EXISTS.toString()
        );

        PersonPermission personPermission =
            personPermissionRepository.findByProgramManagerIdAndGroupIdAndPersonId(
                programManagerId.id(),
                groupId.id(),
                personId.id()
            );

        PersonRegistrationPermissionDisabled event = personPermission.disable();
        personPermissionRepository.save(personPermission);
        notificationPublisher.publish(event, command);
    }
}
