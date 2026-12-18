package com.integra.customermgmt.application.DomainConfiguration.ProgramManagerDomainConfiguration.commands;

import com.integra.common.domain.model.Command;

import lombok.NoArgsConstructor;
import lombok.ToString;

@ToString
@NoArgsConstructor
public class AddProgramMngrDomainConfigurationCommand extends Command{

	public String programManagerId;

	public AddProgramMngrDomainConfigurationCommand(String programManagerId) {
		super();
		this.programManagerId = programManagerId;
	}

}
