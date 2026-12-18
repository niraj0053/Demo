package com.integra.customermgmt.application.DomainConfiguration.GroupDomainConfiguration.commands;

import com.integra.common.domain.model.Command;

import lombok.NoArgsConstructor;
import lombok.ToString;

@ToString
@NoArgsConstructor
public class AddGroupDomainConfigurationCommand extends Command{

	public String programManagerId;
	public String groupId;

	public AddGroupDomainConfigurationCommand(String programManagerId, String groupId) {
		super();
		this.programManagerId = programManagerId;
		this.groupId = groupId;
	}

}
