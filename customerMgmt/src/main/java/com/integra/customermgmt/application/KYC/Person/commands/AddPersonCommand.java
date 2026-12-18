package com.integra.customermgmt.application.KYC.Person.commands;

import com.integra.common.domain.model.Command;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * AddPersonCommand
 */
@ToString
@NoArgsConstructor
public class AddPersonCommand extends Command {

    private String personId;
    private String programManagerId;

    public AddPersonCommand(String personId, String programManagerId) {
        this.setPersonId(personId);
        this.setProgramManagerId(programManagerId);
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
