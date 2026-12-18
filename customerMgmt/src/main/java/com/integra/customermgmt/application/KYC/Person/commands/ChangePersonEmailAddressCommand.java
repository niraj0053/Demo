package com.integra.customermgmt.application.KYC.Person.commands;

import com.integra.common.domain.model.Command;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * ChangeEmailAddressCommand
 */
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ChangePersonEmailAddressCommand extends Command {

    @Schema(example = "919824561458")
    private String personId;

    @Schema(example = "ibkart")
    private String programManagerId;

    @Schema(example = "alluarjun3@integramicro.com")
    private String emailAddress;

    public ChangePersonEmailAddressCommand(
        String tenantId,
        String username,
        String emailAddress,
        String personId,
        String programManagerId
    ) {
        super();
        this.emailAddress = emailAddress;
        this.personId = personId;
        this.programManagerId = programManagerId;
    }

    // public ChangePersonEmailAddressCommand() {
    //     super();
    // }

    public String getEmailAddress() {
        return this.emailAddress;
    }

    public void setEmailAddress(String emailAddress) {
        this.emailAddress = emailAddress;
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
}
