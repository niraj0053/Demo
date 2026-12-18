package com.integra.customermgmt.application.KYC.BankDetails.command;

import com.integra.common.domain.model.Command;
import io.swagger.v3.oas.annotations.media.Schema;

import lombok.ToString;

@ToString
public class ChangePrimaryAccountNumberCommand extends Command {

    @Schema(example = "ibkart")
    public String programMngrId;

    @Schema(example = "6281045")
    public String personId;

    @Schema(example = "38527135008")
    public String primaryAccountNumber;

    @Schema(example = "SBIN0001234")
    public String primaryIfscCode;

}
