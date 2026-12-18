package com.integra.customermgmt.application.Permission.groupPermission.commands;

import com.integra.common.domain.model.Command;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.NoArgsConstructor;
import lombok.ToString;

@ToString
@NoArgsConstructor
public class EnableGroupPersonRegistrationPermissionCommand extends Command {

    @Schema(example = "ibkart")
    public String programManagerId;

    @Schema(example = "Merchant")
    public String groupId;

    @Schema(example = "true")
    public Boolean isPersonRegistrationAllowed;

    public EnableGroupPersonRegistrationPermissionCommand(
        String programManagerId,
        String groupId,
        Boolean isPersonRegistrationAllowed
    ) {
        super();
        this.programManagerId = programManagerId;
        this.groupId = groupId;
        this.isPersonRegistrationAllowed = isPersonRegistrationAllowed;
    }
}
