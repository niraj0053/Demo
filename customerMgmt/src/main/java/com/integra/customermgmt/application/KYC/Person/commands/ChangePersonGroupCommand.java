package com.integra.customermgmt.application.KYC.Person.commands;

import com.integra.common.domain.model.Command;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.ToString;

@ToString
public class ChangePersonGroupCommand extends Command {

    @Schema(example = "ibkart")
    String programManagerId;

    @Schema(example = "123456")
    String personId;

    @Schema(example = "silver")
    String personGroupId;

    public ChangePersonGroupCommand(
        String programManagerId,
        String personId,
        String personGroupId
    ) {
        super();
        this.programManagerId = programManagerId;
        this.personId = personId;
        this.personGroupId = personGroupId;
    }

    public ChangePersonGroupCommand() {
        super();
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

    public String getPersonGroupId() {
        return personGroupId;
    }

    public void setPersonGroupId(String personGroupId) {
        this.personGroupId = personGroupId;
    }
}
