package com.integra.programMngrMgmt.application.command;

import com.integra.common.domain.model.Command;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.NoArgsConstructor;
import lombok.ToString;

@ToString
@NoArgsConstructor
public class ChangeDeviceIdProviderCommand extends Command {

    @Schema(example = "ibkart")
    public String programManagerId;

    @Schema(example = "LOCAL")
    public String provider;

    public ChangeDeviceIdProviderCommand(String programManagerId, String provider) {
        this.programManagerId = programManagerId;
        this.provider = provider;
    }
}
