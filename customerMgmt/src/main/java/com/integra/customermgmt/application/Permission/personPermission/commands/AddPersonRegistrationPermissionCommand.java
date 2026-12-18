package com.integra.customermgmt.application.Permission.personPermission.commands;

import com.integra.common.domain.model.Command;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.NoArgsConstructor;
import lombok.ToString;

@ToString
@NoArgsConstructor
public class AddPersonRegistrationPermissionCommand extends Command {

    @Schema(example = "ibkart")
    public String programManagerId;

    @Schema(example = "Merchant")
    public String groupId;

    @Schema(example = "1234")
    public String personId;

    public AddPersonRegistrationPermissionCommand(
        String programManagerId,
        String groupId,
        String personId
    ) {
        super();
        this.programManagerId = programManagerId;
        this.groupId = groupId;
        this.personId = personId;
    }
}
