package com.integra.customermgmt.domain.model.Group;

import com.integra.common.domain.model.Entity;
import com.integra.common.domain.model.ResultWithDomainEvent;
import com.integra.customermgmt.domain.model.ProgramManagerId;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@ToString
@EqualsAndHashCode
public class Group extends Entity {

    private GroupId groupId;
    private ProgramManagerId programManagerId;
    private String name;
    private String description;

    protected Group() {
        super();
    }

    protected Group(
        GroupId groupId,
        ProgramManagerId programManagerId,
        String name,
        String description
    ) {
        super();
        this.setProgramManagerId(programManagerId);
        this.setGroupId(groupId);
        this.setName(name);
        this.setDescription(description);
    }

    public static ResultWithDomainEvent<Group, GroupAdded> addGroup(
        GroupId aGroupId,
        ProgramManagerId aProgramManagerId,
        String name,
        String description
    ) {
        Group aGroup = new Group(
            aGroupId,
            aProgramManagerId,
            name,
            description
        );
        return new ResultWithDomainEvent<Group, GroupAdded>(
            aGroup,
            new GroupAdded(
                new Group(
                    aGroupId,
                    aProgramManagerId,
                    aGroup.name,
                    aGroup.description
                )
            )
        );
    }

    public GroupId groupId() {
        return groupId;
    }

    private void setGroupId(GroupId groupId) {
        this.assertArgumentNotNull(
                groupId,
                DefinedErrorCodes.ErrorCodes.GROUP_ID_REQUIRED.toString()
            );
        this.groupId = groupId;
    }

    public ProgramManagerId programManagerId() {
        return programManagerId;
    }

    private void setProgramManagerId(ProgramManagerId programManagerId) {
        this.assertArgumentNotNull(
                programManagerId,
                DefinedErrorCodes.ErrorCodes.PROGRAM_MANAGER_ID_REQUIRED.toString()
            );
        this.programManagerId = programManagerId;
    }

    public String name() {
        return name;
    }

    private void setName(String name) {
        this.assertArgumentNotEmpty(
                name,
                DefinedErrorCodes.ErrorCodes.GROUP_NAME_REQUIRED.toString()
            );
        this.assertArgumentNotNull(
                name,
                DefinedErrorCodes.ErrorCodes.GROUP_NAME_SHOULD_NOT_NULL.toString()
            );
        this.name = name;
    }

    public String description() {
        return description;
    }

    private void setDescription(String description) {
        this.assertArgumentNotEmpty(
                description,
                DefinedErrorCodes.ErrorCodes.GROUP_DESCRIPTION_REQUIRED.toString()
            );
        this.assertArgumentNotNull(
                description,
                DefinedErrorCodes.ErrorCodes.GROUP_DESCRIPTION_SHOULD_NOT_NULL.toString()
            );
        this.description = description;
    }
}
