package com.integra.customermgmt.application.Group;

import com.integra.common.AssertionConcern;
import com.integra.common.domain.model.ResultWithDomainEvent;
import com.integra.common.notification.NotificationPublisher;
import com.integra.customermgmt.application.Group.command.AddGroupCommand;
import com.integra.customermgmt.domain.model.Group.Group;
import com.integra.customermgmt.domain.model.Group.GroupAdded;
import com.integra.customermgmt.domain.model.Group.GroupId;
import com.integra.customermgmt.domain.model.Group.GroupRepository;
import com.integra.customermgmt.domain.model.ProgramManagerId;
import com.integra.customermgmt.domain.model.ProgramManagerService;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;
import org.springframework.transaction.annotation.Transactional;

public class GroupApplicationServices extends AssertionConcern {

    private NotificationPublisher notificationPublisher;
    private ProgramManagerService programManagerService;
    private GroupRepository groupRepository;

    public GroupApplicationServices(
        NotificationPublisher notificationPublisher,
        ProgramManagerService programManagerService,
        GroupRepository groupRepository
    ) {
        super();
        this.notificationPublisher = notificationPublisher;
        this.programManagerService = programManagerService;
        this.groupRepository = groupRepository;
    }

    @Transactional
    public void addGroup(AddGroupCommand command) {
        ProgramManagerId aProgramMngrId = new ProgramManagerId(
            command.getProgramManagerId()
        );
        Boolean programMngrActive = programManagerService.isActive(
            aProgramMngrId
        );
        this.assertActive(
                programMngrActive,
                DefinedErrorCodes.ErrorCodes.PM_NOT_ACTIVE.toString()
            );

        GroupId aGroupId = new GroupId(command.getGroupId());

        Boolean groupExists = groupRepository.existsByGroupIdAndProgramMngrId(
            aGroupId,
            aProgramMngrId
        );
        this.assertElementNotExists(
                groupExists,
                DefinedErrorCodes.ErrorCodes.GROUP_ID_ALREADY_EXISTS.toString()
            );

        ResultWithDomainEvent<Group, GroupAdded> rwe = Group.addGroup(
            aGroupId,
            aProgramMngrId,
            command.getGroupName(),
            command.getGroupDescription()
        );

        groupRepository.save(rwe.result);
        notificationPublisher.publish(rwe.event, command);
    }

    @Transactional
    public Boolean isPresent(String groupId, String programMngrId) {
        ProgramManagerId aProgramMngrId = new ProgramManagerId(programMngrId);
        Boolean programMngrActive = programManagerService.isActive(
            aProgramMngrId
        );
        this.assertActive(
                programMngrActive,
                DefinedErrorCodes.ErrorCodes.PM_NOT_ACTIVE.toString()
            );

        GroupId aGroupId = new GroupId(groupId);

        Boolean groupExists = groupRepository.existsByGroupIdAndProgramMngrId(
            aGroupId,
            aProgramMngrId
        );
        return groupExists;
    }
}
