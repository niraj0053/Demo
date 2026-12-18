package com.integra.customermgmt.application.KYC.Person.commands;

import com.integra.common.domain.model.Command;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.ToString;

@ToString
public class ChangeCustomFeildCommand extends Command {

    @Schema(example  = "ibkart")
    String programManagerId;

    @Schema(example = "1234567890")
    String personId;

    @Schema(example = "upi")
    String customFieldId;

    @Schema(example = "ibkart@upi")
    String customFieldValue;

    public ChangeCustomFeildCommand(String programManagerId, String personId, String customFieldId,
            String customFieldValue) {
        super();
        this.programManagerId = programManagerId;
        this.personId = personId;
        this.customFieldId = customFieldId;
        this.customFieldValue = customFieldValue;
    }

    public String getProgramManagerId() {
        return programManagerId;
    }

    public void setProgramManagerId(String programManagerId) {
        this.programManagerId = programManagerId;
    }

    public String getPersonId() {
        return personId;
    }

    public void setPersonId(String personId) {
        this.personId = personId;
    }

    public String getCustomFieldId() {
        return customFieldId;
    }

    public void setCustomFieldId(String customFieldId) {
        this.customFieldId = customFieldId;
    }

    public String getCustomFieldValue() {
        return customFieldValue;
    }

    public void setCustomFieldValue(String customFieldValue) {
        this.customFieldValue = customFieldValue;
    }

    public ChangeCustomFeildCommand() {
        super();
    }

}
