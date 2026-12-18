package com.integra.customermgmt.application.DomainConfiguration.commands;

import com.integra.common.domain.model.Command;
import lombok.NoArgsConstructor;
import lombok.ToString;

@ToString
@NoArgsConstructor
public class ChangeKycDomainConfigurationCommand extends Command {

    public Boolean kycEnabled;
    public Boolean minimalKycEnabled;
    public Boolean fullKycEnabled;
    
    public ChangeKycDomainConfigurationCommand(
        Boolean kycEnabled,
        Boolean minimalKycEnabled,
        Boolean fullKycEnabled
       
    ) {
        super();
        this.kycEnabled = kycEnabled;
        this.minimalKycEnabled = minimalKycEnabled;
        this.fullKycEnabled = fullKycEnabled;
        
    }
}
