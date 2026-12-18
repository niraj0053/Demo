package com.integra.customermgmt.application.DomainConfiguration.ProgramManagerDomainConfiguration.commands;

import com.integra.common.domain.model.Command;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.NoArgsConstructor;
import lombok.ToString;

@ToString
@NoArgsConstructor
public class ChangeProgramMngrKycDomainConfigCommand extends Command {

    @Schema(example = "ibkart")
    public String programManagerId;

    @Schema(example = "true")
    public Boolean kycEnabled;

    @Schema(example = "true")
    public Boolean minimalKycEnabled;

    @Schema(example = "true")
    public Boolean fullKycEnabled;

    @Schema(example = "LOCAL")
    public String deviceIdGeneratorType;

    @Schema(example = "true")
    public Boolean thridPartyDeviceMapperEnabled;

    @Schema(example = "CSO")
    public String thridPartyDeviceMapperType;

    public ChangeProgramMngrKycDomainConfigCommand(String programManagerId, Boolean kycEnabled,
            Boolean minimalKycEnabled, Boolean fullKycEnabled, String deviceIdGeneratorType,
            Boolean thridPartyDeviceMapperEnabled, String thridPartyDeviceMapperType) {
        super();
        this.programManagerId = programManagerId;
        this.kycEnabled = kycEnabled;
        this.minimalKycEnabled = minimalKycEnabled;
        this.fullKycEnabled = fullKycEnabled;
        this.deviceIdGeneratorType = deviceIdGeneratorType;
        this.thridPartyDeviceMapperEnabled = thridPartyDeviceMapperEnabled;
        this.thridPartyDeviceMapperType = thridPartyDeviceMapperType;
    }
}
