package com.integra.customermgmt.application.Permission.groupPermission.commands;

import com.integra.common.domain.model.Command;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.NoArgsConstructor;
import lombok.ToString;

@ToString
@NoArgsConstructor
public class DisableGroupPersonRegistrationPermissionCommand extends Command {

    @Schema(example = "ibkart")
    public String programManagerId;

    @Schema(example = "Merchant")
    public String groupId;
    

    public DisableGroupPersonRegistrationPermissionCommand(
        String programManagerId,
        String groupId
        
    ) {
        super();
        this.programManagerId = programManagerId;
        this.groupId = groupId;
    }
}
