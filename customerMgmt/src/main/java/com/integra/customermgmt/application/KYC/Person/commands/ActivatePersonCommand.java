package com.integra.customermgmt.application.KYC.Person.commands;

import com.integra.common.domain.model.Command;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.NoArgsConstructor;
import lombok.ToString;

@ToString
@NoArgsConstructor
public class ActivatePersonCommand extends Command {

    @Schema(example = "123456")
    private String personId;

    @Schema(example = "ibkart")
    private String programMngrId;

    @Schema(example = "To avail benefits")
    private String reasonToActivate;

    public ActivatePersonCommand(
        String aPersonId,
        String aProgramMngrId,
        String aReasonToActivate
    ) {
        this.personId = aPersonId;
        this.programMngrId = aProgramMngrId;
        this.reasonToActivate = aReasonToActivate;
    }

    public String getPersonId() {
        return personId;
    }

    public void setPersonId(String personId) {
        this.personId = personId;
    }

    public String getProgramMngrId() {
        return programMngrId;
    }

    public void setProgramMngrId(String programMngrId) {
        this.programMngrId = programMngrId;
    }

    public String getReasonToActivate() {
        return reasonToActivate;
    }

    public void setReasonToActivate(String reasonToActivate) {
        this.reasonToActivate = reasonToActivate;
    }
}
