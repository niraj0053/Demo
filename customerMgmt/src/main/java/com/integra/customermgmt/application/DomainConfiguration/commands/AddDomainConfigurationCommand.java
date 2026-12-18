package com.integra.customermgmt.application.DomainConfiguration.commands;

import com.integra.common.domain.model.Command;
import lombok.NoArgsConstructor;
import lombok.ToString;

@ToString
@NoArgsConstructor
public class AddDomainConfigurationCommand extends Command {

    public Boolean kycEnabled;
    public Boolean minimalKycEnabled;
    public Boolean fullKycEnabled;
    public Boolean personBrokerIdRequired;

    public AddDomainConfigurationCommand(
        Boolean kycEnabled,
        Boolean minimalKycEnabled,
        Boolean fullKycEnabled,
        Boolean personBrokerIdRequired
    ) {
        super();
        this.kycEnabled = kycEnabled;
        this.minimalKycEnabled = minimalKycEnabled;
        this.fullKycEnabled = fullKycEnabled;
        this.personBrokerIdRequired = personBrokerIdRequired;
    }
}
