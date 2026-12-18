package com.integra.programMngrMgmt.application.command;

import com.integra.common.domain.model.Command;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.ToString;

/**
 * AddProgramManagerCommand
 */
@ToString
public class AddProgramManagerCommand extends Command {

	@Schema(example = "ibkart")
	private String programManagerId;

	@Schema(example = "ibkart")
	private String programManagerName;

	public AddProgramManagerCommand(String programManangerId, String programeManagerName) {
		super();
		this.setProgramManagerId(programManangerId);
		this.setProgramManagerName(programeManagerName);
	}

	public String getProgramManagerId() {
		return programManagerId;
	}

	public void setProgramManagerId(String programManagerId) {
		this.programManagerId = programManagerId;
	}

	public String getProgramManagerName() {
		return programManagerName;
	}

	public void setProgramManagerName(String programManagerName) {
		this.programManagerName = programManagerName;
	}

}
