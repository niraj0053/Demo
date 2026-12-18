package com.integra.customermgmt.application.DomainConfiguration.GroupDomainConfiguration.commands;

import com.integra.common.domain.model.Command;
import lombok.NoArgsConstructor;
import lombok.ToString;

@ToString
@NoArgsConstructor
public class ChangeGroupKycDomainConfigurationCommand extends Command {

    public String programManagerId;
    public String groupId;
    public Boolean kycEnabled;
    public Boolean minimalKycEnabled;
    public Boolean fullKycEnabled;

    public ChangeGroupKycDomainConfigurationCommand(
        String programManagerId,
        String groupId,
        Boolean kycEnabled,
        Boolean minimalKycEnabled,
        Boolean fullKycEnabled
     
    ) {
        super();
        this.programManagerId = programManagerId;
        this.groupId = groupId;
        this.kycEnabled = kycEnabled;
        this.minimalKycEnabled = minimalKycEnabled;
        this.fullKycEnabled = fullKycEnabled;
        
    }
}
