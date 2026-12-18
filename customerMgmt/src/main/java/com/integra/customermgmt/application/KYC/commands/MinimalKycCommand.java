package com.integra.customermgmt.application.KYC.commands;

import com.integra.common.domain.model.Command;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * MinimalKycCommand
 */
@ToString
@NoArgsConstructor
public class MinimalKycCommand extends Command {

    @Schema(example = "919824561458")
    private String personId;

    @Schema(example = "integra")
    private String programManagerId;

    @Schema(
        example = "412545891245",
        description = "Offically valid document, please refer RBI PPI Master document"
    )
    private String ovdId;

    @Schema(
        example = "AADHAAR",
        description = "Offically valid document type, please refer RBI PPI Master document"
    )
    private String ovdType;

    @Schema(description = "base64 encoded ovd snapshot")
    private String ovdValue;

    public MinimalKycCommand(
        String personId,
        String programManagerId,
        String ovdId,
        String ovdType,
        String ovdValue
    ) {
        this.personId = personId;
        this.programManagerId = programManagerId;
        this.ovdId = ovdId;
        this.ovdType = ovdType;
        this.ovdValue = ovdValue;
    }

    public String getOvdId() {
        return ovdId;
    }

    public void setOvdId(String ovdId) {
        this.ovdId = ovdId;
    }

    public String getOvdType() {
        return ovdType;
    }

    public void setOvdType(String ovdType) {
        this.ovdType = ovdType;
    }

    public String getOvdValue() {
        return ovdValue;
    }

    public void setOvdValue(String ovdValue) {
        this.ovdValue = ovdValue;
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
