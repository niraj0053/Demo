package com.integra.customermgmt.application.KYC.BankDetails.command;

import com.integra.common.domain.model.Command;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.ToString;

@ToString
public class AddBankDetailsCommand extends Command {

    @Schema(example = "ibkart")
    public String programMngrId;
    
    @Schema(example = "91", minLength = 2, maxLength = 2)
    public String mobileCountryCode;

    @Schema(example = "6280458043")
    public String mobileNumber;


}
