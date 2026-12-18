package com.integra.customermgmt.application.KYC.Person.commands;

import com.integra.common.domain.model.Command;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.ToString;

/**
 * ChangeBankDetails
 */
@ToString
public class ChangePersonSettlementAccountCommand extends Command {

    @Schema(example = "967710110007772", minLength = 9, maxLength = 18)
    private String accountNumber;

    @Schema(example = "HDFC0002468", maxLength = 11, minLength = 11)
    private String accountIfsc;

    @Schema(example = "919824561458")
    private String personId;

    @Schema(example = "ibkart")
    private String programManagerId;

    public ChangePersonSettlementAccountCommand() {
        super();
    }

    public ChangePersonSettlementAccountCommand(
        String accountNumber,
        String accountIfsc,
        String personId,
        String programManagerId
    ) {
        this.accountNumber = accountNumber;
        this.accountIfsc = accountIfsc;
        this.personId = personId;
        this.programManagerId = programManagerId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getAccountIfsc() {
        return accountIfsc;
    }

    public void setAccountIfsc(String accountIfsc) {
        this.accountIfsc = accountIfsc;
    }

    public String getPersonId() {
        return personId;
    }

    public void setPersonId(String personId) {
        this.personId = personId;
    }

    public String getProgramManagerId() {
        return programManagerId;
    }

    public void setProgramManagerId(String programManagerId) {
        this.programManagerId = programManagerId;
    }
}
