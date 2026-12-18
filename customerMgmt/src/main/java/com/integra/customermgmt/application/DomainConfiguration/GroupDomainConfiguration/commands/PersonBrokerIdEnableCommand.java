package com.integra.customermgmt.application.DomainConfiguration.GroupDomainConfiguration.commands;

import com.integra.common.domain.model.Command;
import lombok.NoArgsConstructor;
import lombok.ToString;

@ToString
@NoArgsConstructor
public class PersonBrokerIdEnableCommand extends Command {

    public String programManagerId;
    public String groupId;

    public PersonBrokerIdEnableCommand(
        String programManagerId,
        String groupId
    ) {
        super();
        this.programManagerId = programManagerId;
        this.groupId = groupId;
    }
}
