package com.integra.customermgmt.domain.model.Permission.personPermission;

public interface PersonPermissionRepository {
    Boolean isPermissionExists(
        String programManagerId,
        String groupId,
        String personId
    );
    void save(PersonPermission personPermission);

    public PersonPermission findByProgramManagerIdAndGroupIdAndPersonId(
        String programManagerId,
        String groupId,
        String personId
    );

}
