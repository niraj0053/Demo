package com.integra.customermgmt.application.KYC.Person.commands;

import com.integra.common.domain.model.Command;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.NoArgsConstructor;
import lombok.ToString;

@ToString
@NoArgsConstructor
public class BlockPersonCommand extends Command {

    @Schema(example = "123456")
    private String personId;

    @Schema(example = "ibkart")
    private String programMngrId;

    @Schema(example = "To avail benefits")
    private String reasonToBlock;

    public BlockPersonCommand(
        String aPersonId,
        String aProgramMngrId,
        String aReasonToBlock
    ) {
        this.personId = aPersonId;
        this.programMngrId = aProgramMngrId;
        this.reasonToBlock = aReasonToBlock;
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

    public String getReasonToBlock() {
        return reasonToBlock;
    }

    public void setReasonToBlock(String reasonToBlock) {
        this.reasonToBlock = reasonToBlock;
    }
}
