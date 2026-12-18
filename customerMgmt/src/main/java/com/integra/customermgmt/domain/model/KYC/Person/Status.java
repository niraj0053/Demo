package com.integra.customermgmt.domain.model.KYC.Person;

import com.integra.common.domain.model.ValueObject;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;
import lombok.ToString;

// class Status attributes: personStatus enum active, block, suspend
// class attributes: personStatus, reson

/**
 * Status
 */
@ToString
public class Status extends ValueObject {

    public enum PersonStatus {
        ACTIVE,
        BLOCK,
        SUSPEND,
    }

    private PersonStatus personStatus;
    private String reason;

    public Status() {
        super();
        this.setPersonStatus(PersonStatus.ACTIVE);
        this.reason = null;
    }

    public Status(PersonStatus personStatus, String reason) {
        this.setPersonStatus(personStatus);
        this.setReason(reason);
    }

    public Boolean isActive() {
        if (this.personStatus == PersonStatus.ACTIVE) {
            return true;
        } else {
            return false;
        }
    }

    public PersonStatus getPersonStatus() {
        return personStatus;
    }

    public String getReason() {
        return reason;
    }

    private void setPersonStatus(PersonStatus personStatus) {
        this.assertArgumentNotNull(
                personStatus,
                DefinedErrorCodes.ErrorCodes.PERSON_STATUS_REQUIRED.toString()
            );
        this.assertArgumentNotEmpty(
                personStatus.toString(),
                DefinedErrorCodes.ErrorCodes.PERSON_STATUS_REQUIRED.toString()
            );
        this.personStatus = personStatus;
    }

    private void setReason(String reason) {
        this.reason = reason;
    }

    //create method to change status to active
    public Status changeStatusToActive(String reason) {
        this.setPersonStatus(personStatus.ACTIVE);
        this.reason = reason;
        return this;
    }

    //create method to change status to block
    public Status changeStatusToBlock(String reason) {
        this.setPersonStatus(personStatus.BLOCK);
        this.reason = reason;
        return this;
    }

    //create method to change status to suspend
    public Status changeStatusToSuspend(String reason) {
        this.setPersonStatus(personStatus.SUSPEND);
        this.reason = reason;
        return this;
    }
}
