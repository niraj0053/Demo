package com.integra.customermgmt.domain.model.Permission.personPermission;

import com.integra.common.domain.model.Entity;
import com.integra.common.domain.model.ResultWithDomainEvent;
import com.integra.customermgmt.domain.model.Group.GroupId;
import com.integra.customermgmt.domain.model.KYC.Person.PersonID;
import com.integra.customermgmt.domain.model.Permission.groupPermission.GroupPermission;
import com.integra.customermgmt.domain.model.ProgramManagerId;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;
import lombok.ToString;

/**
 * PersonRegisterConfiguration
 */

@ToString
public class PersonPermission extends Entity {

    private ProgramManagerId programManagerId;
    private GroupId groupId;
    private PersonID personId;
    private Boolean isPersonRegistrationAllowed;

    public PersonPermission(
        ProgramManagerId programMngrId,
        GroupId groupId,
        PersonID personId,
        Boolean isPersonRegisterAllowed
    ) {
        super();
        this.setProgramManagerId(programMngrId);
        this.setGroupId(groupId);
        this.setPersonID(personId);
        this.setIsPersonRegistrationAllowed(isPersonRegisterAllowed);
    }

    public static ResultWithDomainEvent<
        PersonPermission,
        PersonRegistrationPermissionAdded
    > addPersonPermission(
        ProgramManagerId programManagerId,
        GroupId groupId,
        PersonID personId,
        GroupPermission groupPermission
    ) {
        PersonPermission personPermission = new PersonPermission(
            programManagerId,
            groupId,
            personId,
            groupPermission.isPersonRegistrationAllowed()
        );

        return new ResultWithDomainEvent<>(
            personPermission,
            new PersonRegistrationPermissionAdded(personPermission)
        );
    }

    public PersonRegistrationPermissionEnabled enable() {
        this.setIsPersonRegistrationAllowed(true);
        return new PersonRegistrationPermissionEnabled(this);
    }

    public PersonRegistrationPermissionDisabled disable() {
        this.setIsPersonRegistrationAllowed(false);
        return new PersonRegistrationPermissionDisabled(this);
    }

    public ProgramManagerId programManagerId() {
        return this.programManagerId;
    }

    public GroupId groupId() {
        return this.groupId;
    }

    public PersonID personId() {
        return this.personId;
    }

    public Boolean isPersonRegisterAllowed() {
        return this.isPersonRegistrationAllowed;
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

    private void setPersonID(PersonID aPersonID) {
        this.assertArgumentNotNull(
                aPersonID,
                DefinedErrorCodes.ErrorCodes.PERSON_ID_REQUIRED.toString()
            );
        this.personId = aPersonID;
    }

    private void setIsPersonRegistrationAllowed(
        Boolean isPersonRegisterAllowed
    ) {
        this.assertArgumentNotNull(
                isPersonRegisterAllowed,
                DefinedErrorCodes.ErrorCodes.PERSON_REGISTER_ALLOWED_REQUIRED.toString()
            );
        this.isPersonRegistrationAllowed = isPersonRegisterAllowed;
    }
}
