package com.integra.programMngrMgmt.application.Exception.command;

import com.integra.common.domain.model.Command;

import io.swagger.v3.oas.annotations.media.Schema;

public class AddApplicationExceptionCommand extends Command {

	@Schema(example = "ibkart_001")
	public String definedErrorCode;

	@Schema(example = "400")
	public int httpStatusCode;

	@Schema(example = "001")
	public String errorCode;

	@Schema(example = "Bad Request")
	public String errorMessage;

	@Schema(example = "Please send the full data")
	public String debugMessage;

	public AddApplicationExceptionCommand(String definedErrorCode, int httpStatusCode, String errorCode,
			String errorMessage, String debugMessage) {
		super();
		this.definedErrorCode = definedErrorCode;
		this.httpStatusCode = httpStatusCode;
		this.errorCode = errorCode;
		this.errorMessage = errorMessage;
		this.debugMessage = debugMessage;
	}

}
