package com.integra.programMngrMgmt.application.command;

import com.integra.common.domain.model.Command;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * ActivateProgramMngrCommand
 */
@ToString
@NoArgsConstructor
public class ActivateProgramMngrCommand extends Command {

	@Schema(example = "ibkart")

	private String programManagerId;

	public ActivateProgramMngrCommand(String programManagerId) {
		super();
		this.programManagerId = programManagerId;
	}

	public String getProgramManagerId() {
		return programManagerId;
	}

	public void setProgramManagerId(String programManagerId) {
		this.programManagerId = programManagerId;
	}

}
