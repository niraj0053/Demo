package com.integra.customermgmt.application.KYC.commands;

import com.integra.common.domain.model.Command;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * PerformFullKycCommand
 */
@ToString
@NoArgsConstructor
public class PerformFullKycCommand extends Command {

    @Schema(example = "919824561458")
    private String personId;

    @Schema(example = "integra")
    private String programManagerId;

    private String fullKycData;

    public PerformFullKycCommand(
        String personId,
        String programManagerId,
        String fullKycData
    ) {
        setPersonId(personId);
        setProgramManagerId(programManagerId);
        setFullKycData(fullKycData);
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

    public String getFullKycData() {
        return fullKycData;
    }

    public void setFullKycData(String fullKycData) {
        this.fullKycData = fullKycData;
    }
}
