package com.integra.customermgmt.application.Group.command;

import com.integra.common.domain.model.Command;

import io.swagger.v3.oas.annotations.media.Schema;

public class AddGroupCommand extends Command{

	@Schema(example = "ibkart")
	private String programManagerId;

	@Schema(example = "Merchant")
	private String groupId;

	@Schema(example = "Merchant")
	private String groupName;

	@Schema(example = "This group represents merchants")
	private String groupDescription;

	public AddGroupCommand() {
		super();
		// TODO Auto-generated constructor stub
	}

	protected AddGroupCommand(String programManagerId, String groupId, String groupName, String groupDescription) {
		super();
		this.programManagerId = programManagerId;
		this.groupId = groupId;
		this.groupName = groupName;
		this.groupDescription = groupDescription;
	}

	public String getProgramManagerId() {
		return programManagerId;
	}

	public void setProgramManagerId(String programManagerId) {
		this.programManagerId = programManagerId;
	}

	public String getGroupId() {
		return groupId;
	}

	public void setGroupId(String groupId) {
		this.groupId = groupId;
	}

	public String getGroupName() {
		return groupName;
	}

	public void setGroupName(String groupName) {
		this.groupName = groupName;
	}

	public String getGroupDescription() {
		return groupDescription;
	}

	public void setGroupDescription(String groupDescription) {
		this.groupDescription = groupDescription;
	}

}
