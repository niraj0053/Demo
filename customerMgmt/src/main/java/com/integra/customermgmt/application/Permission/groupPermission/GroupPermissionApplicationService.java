package com.integra.customermgmt.application.Permission.groupPermission;

import com.integra.common.AssertionConcern;
import com.integra.common.domain.model.ResultWithDomainEvent;
import com.integra.common.notification.NotificationPublisher;
import com.integra.customermgmt.application.Permission.groupPermission.commands.AddGroupPersonRegistrationPermissionCommand;
import com.integra.customermgmt.application.Permission.groupPermission.commands.DisableGroupPersonRegistrationPermissionCommand;
import com.integra.customermgmt.application.Permission.groupPermission.commands.EnableGroupPersonRegistrationPermissionCommand;
import com.integra.customermgmt.domain.model.Group.GroupId;
import com.integra.customermgmt.domain.model.Group.GroupRepository;
import com.integra.customermgmt.domain.model.Permission.groupPermission.GroupPermission;
import com.integra.customermgmt.domain.model.Permission.groupPermission.GroupPermissionRepository;
import com.integra.customermgmt.domain.model.Permission.groupPermission.GroupPersonRegistrationPermissionAdded;
import com.integra.customermgmt.domain.model.Permission.groupPermission.GroupPersonRegistrationPermissionDisabled;
import com.integra.customermgmt.domain.model.Permission.groupPermission.GroupPersonRegistrationPermissionEnabled;
import com.integra.customermgmt.domain.model.ProgramManagerId;
import com.integra.customermgmt.domain.model.ProgramManagerService;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;
import org.springframework.transaction.annotation.Transactional;

public class GroupPermissionApplicationService extends AssertionConcern {

    private GroupPermissionRepository groupPermissionRepository;
    private ProgramManagerService programManagerService;
    private GroupRepository groupRepository;
    private NotificationPublisher notificationService;

    public GroupPermissionApplicationService(
        GroupPermissionRepository groupPermissionRepository,
        ProgramManagerService programManagerService,
        GroupRepository groupRepository,
        NotificationPublisher notificationService
    ) {
        this.groupPermissionRepository = groupPermissionRepository;
        this.programManagerService = programManagerService;
        this.groupRepository = groupRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public void add(AddGroupPersonRegistrationPermissionCommand command) {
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

        Boolean existingGroupPermission =
            groupPermissionRepository.isPermissionExists(
                programManagerId.id(),
                groupId.id()
            );

        this.assertElementNotExists(
                existingGroupPermission,
                DefinedErrorCodes.ErrorCodes.GROUP_PERMISSION_ALREADY_EXISTS.toString()
            );
        ResultWithDomainEvent<
            GroupPermission,
            GroupPersonRegistrationPermissionAdded
        > rwe = GroupPermission.addGroupPermission(programManagerId, groupId);

        groupPermissionRepository.save(rwe.result);
        notificationService.publish(rwe.event, command);
    }

    @Transactional
    public void enablePersonRegistrationt(
        EnableGroupPersonRegistrationPermissionCommand command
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

        Boolean isGroupPermissionExists =
            groupPermissionRepository.isPermissionExists(
                programManagerId.id(),
                groupId.id()
            );

        assertElementExists(
            isGroupPermissionExists,
            DefinedErrorCodes.ErrorCodes.GROUP_PERMISSION_NOT_EXISTS.toString()
        );

        GroupPermission groupPermission =
            groupPermissionRepository.findByProgramManagerIdAndGroupId(
                programManagerId.id(),
                groupId.id()
            );

        GroupPersonRegistrationPermissionEnabled event =
            groupPermission.enable();
        groupPermissionRepository.save(groupPermission);
        notificationService.publish(event, command);
    }

    @Transactional
    public void disablePersonRegistration(
        DisableGroupPersonRegistrationPermissionCommand command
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

        Boolean isGroupPermissionExists =
            groupPermissionRepository.isPermissionExists(
                programManagerId.id(),
                groupId.id()
            );

        assertElementExists(
            isGroupPermissionExists,
            DefinedErrorCodes.ErrorCodes.GROUP_PERMISSION_NOT_EXISTS.toString()
        );
        GroupPermission groupPermission =
            groupPermissionRepository.findByProgramManagerIdAndGroupId(
                programManagerId.id(),
                groupId.id()
            );

        GroupPersonRegistrationPermissionDisabled event =
            groupPermission.disable();
        groupPermissionRepository.save(groupPermission);
        notificationService.publish(event, command);
    }
}
