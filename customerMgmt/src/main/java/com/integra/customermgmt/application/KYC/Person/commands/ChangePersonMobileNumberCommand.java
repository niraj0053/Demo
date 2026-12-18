package com.integra.customermgmt.application.KYC.Person.commands;

import com.integra.common.domain.model.Command;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.ToString;

@ToString
public class ChangePersonMobileNumberCommand extends Command {

    @Schema(example = "919824561458")
    private String personId;

    @Schema(example = "ibkart")
    private String programManagerId;

    @Schema(example = "91")
    private String mobileCountryCode;

    @Schema(example = "9824561458")
    private String mobileNumber;

    public ChangePersonMobileNumberCommand(
        String personId,
        String programManagerId,
        String mobileCountryCode,
        String mobileNumber
    ) {
        super();
        this.personId = personId;
        this.programManagerId = programManagerId;
        this.mobileCountryCode = mobileCountryCode;
        this.mobileNumber = mobileNumber;
    }

    public ChangePersonMobileNumberCommand() {
        super();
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

    public String getMobileCountryCode() {
        return mobileCountryCode;
    }

    public void setMobileCountryCode(String mobileCountryCode) {
        this.mobileCountryCode = mobileCountryCode;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }
}
