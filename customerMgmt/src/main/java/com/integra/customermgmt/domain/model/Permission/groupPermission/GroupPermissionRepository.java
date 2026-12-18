package com.integra.customermgmt.domain.model.Permission.groupPermission;

public interface GroupPermissionRepository {
    Boolean isPermissionExists(String programManagerId, String groupId);

    void save(GroupPermission groupPermission);

    public GroupPermission findByProgramManagerIdAndGroupId(
        String programManagerId,
        String groupId
    );

    
}
