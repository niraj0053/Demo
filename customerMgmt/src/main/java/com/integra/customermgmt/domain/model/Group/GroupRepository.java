package com.integra.customermgmt.domain.model.Group;

import com.integra.customermgmt.domain.model.ProgramManagerId;

public interface GroupRepository {

	public void save(Group group);
	
	public Group getGroup(GroupId groupId);

	public Boolean existsByGroupIdAndProgramMngrId(GroupId groupId, ProgramManagerId programManagerId);
}
