package com.integra.customermgmt.application.KYC.Person.commands;

import com.integra.common.domain.model.Command;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.ToString;

/**
 * ChangeFullName
 */
@ToString
public class ChangePersonFullNameCommand extends Command {

    @Schema(example = "Alluu")
    private String firstName;

    @Schema(example = "Arjun")
    private String lastName;

    @Schema(example = "919824561458")
    private String personId;

    @Schema(example = "ibkart")
    private String programManagerId;

    public ChangePersonFullNameCommand() {
        super();
    }

    public ChangePersonFullNameCommand(
        String firstName,
        String lastName,
        String personId,
        String programManagerId
    ) {
        super();
        this.firstName = firstName;
        this.lastName = lastName;
        this.personId = personId;
        this.programManagerId = programManagerId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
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
