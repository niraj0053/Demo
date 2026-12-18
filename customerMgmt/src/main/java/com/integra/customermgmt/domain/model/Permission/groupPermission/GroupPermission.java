package com.integra.customermgmt.domain.model.Permission.groupPermission;

import com.integra.common.domain.model.Entity;
import com.integra.common.domain.model.ResultWithDomainEvent;
import com.integra.customermgmt.domain.model.Group.GroupId;
import com.integra.customermgmt.domain.model.ProgramManagerId;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;
import lombok.ToString;

@ToString
public class GroupPermission extends Entity {

    private ProgramManagerId programManagerId;
    private GroupId groupId;
    private Boolean isPersonRegistrationAllowed;

    public GroupPermission(
        ProgramManagerId programManagerId,
        GroupId groupId,
        Boolean isPersonRegistrationAllowed
    ) {
        super();
        this.setProgramManagerId(programManagerId);
        this.setGroupId(groupId);
        this.setIsPersonRegistrationAllowed(isPersonRegistrationAllowed);
    }

    public static ResultWithDomainEvent<
        GroupPermission,
        GroupPersonRegistrationPermissionAdded
    > addGroupPermission(ProgramManagerId programManagerId, GroupId groupId) {
        GroupPermission groupPermission = new GroupPermission(
            programManagerId,
            groupId,
            false // Default value for isPersonRegistrationAllowed
        );
        return new ResultWithDomainEvent<>(
            groupPermission,
            new GroupPersonRegistrationPermissionAdded(groupPermission)
        );
    }

    public GroupPersonRegistrationPermissionEnabled enable() {
        this.setIsPersonRegistrationAllowed(true);
        return new GroupPersonRegistrationPermissionEnabled(this);
    }

    public GroupPersonRegistrationPermissionDisabled disable() {
        this.setIsPersonRegistrationAllowed(false);
        return new GroupPersonRegistrationPermissionDisabled(this);
    }

    public ProgramManagerId programManagerId() {
        return programManagerId;
    }

    public GroupId groupId() {
        return groupId;
    }

    public Boolean isPersonRegistrationAllowed() {
        return isPersonRegistrationAllowed;
    }

    private void setProgramManagerId(ProgramManagerId programManagerId) {
        this.assertArgumentNotNull(
                programManagerId,
                DefinedErrorCodes.ErrorCodes.PROGRAM_MANAGER_ID_REQUIRED.toString()
            );
        this.programManagerId = programManagerId;
    }

    private void setGroupId(GroupId groupId) {
        this.assertArgumentNotNull(
                groupId,
                DefinedErrorCodes.ErrorCodes.GROUP_ID_REQUIRED.toString()
            );
        this.groupId = groupId;
    }

    private void setIsPersonRegistrationAllowed(Boolean allowed) {
        this.assertArgumentNotNull(
                allowed,
                DefinedErrorCodes.ErrorCodes.PERSON_REGISTER_ALLOWED_REQUIRED.toString()
            );
        this.isPersonRegistrationAllowed = allowed;
    }
}
