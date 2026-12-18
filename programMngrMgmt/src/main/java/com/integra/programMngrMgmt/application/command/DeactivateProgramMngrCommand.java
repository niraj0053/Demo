package com.integra.programMngrMgmt.application.command;

import com.integra.common.domain.model.Command;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * DeactivateProgramMngrCommand
 */
@ToString
@NoArgsConstructor
public class DeactivateProgramMngrCommand extends Command {

	@Schema(example = "ibkart")
	private String programManagerId;

	public DeactivateProgramMngrCommand(String aProgramManagerId) {
		super();
		this.setProgramManagerId(aProgramManagerId);
	}

	public String getProgramManagerId() {
		return programManagerId;
	}

	public void setProgramManagerId(String programManagerId) {
		this.programManagerId = programManagerId;
	}

}
