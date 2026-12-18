package com.integra.customermgmt.application.KYC.commands;

import com.integra.common.domain.model.Command;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.NoArgsConstructor;
import lombok.ToString;

@ToString
@NoArgsConstructor
public class PerformNoKycCommand extends Command {

    @Schema(example = "919824561458")
    private String personId;

    @Schema(example = "integra")
    private String programManagerId;

    @Schema(example = "some additional data/NA")
    private String noKycData;

    public PerformNoKycCommand(
        String personId,
        String programManagerId,
        String noKycData
    ) {
        super();
        setPersonId(personId);
        setProgramManagerId(programManagerId);
        setNoKycData(noKycData);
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

    public String getNoKycData() {
        return noKycData;
    }

    public void setNoKycData(String noKycData) {
        this.noKycData = noKycData;
    }
}
