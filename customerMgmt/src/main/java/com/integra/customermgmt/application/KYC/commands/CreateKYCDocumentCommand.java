package com.integra.customermgmt.application.KYC.commands;

import com.integra.common.domain.model.Command;

import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * CreateKYCDocument
 */
@ToString
@NoArgsConstructor
public class CreateKYCDocumentCommand extends Command{

	public String programManagerId;
	public String groupId;
	public String personId;

	public CreateKYCDocumentCommand(String programManagerId, String groupId, String personId) {
		super();
		this.programManagerId = programManagerId;
		this.groupId = groupId;
		this.personId = personId;
	}

	public String getProgramManagerId() {
		return programManagerId;
	}

	public void setProgramManagerId(String programManagerId) {
		this.programManagerId = programManagerId;
	}

	public String getGroupId() {
		return groupId;
	}

	public void setGroupId(String groupId) {
		this.groupId = groupId;
	}

	public String getPersonId() {
		return personId;
	}

	public void setPersonId(String personId) {
		this.personId = personId;
	}

}
