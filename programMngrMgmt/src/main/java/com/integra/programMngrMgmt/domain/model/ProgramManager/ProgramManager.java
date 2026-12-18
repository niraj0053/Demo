package com.integra.programMngrMgmt.domain.model.ProgramManager;

import com.integra.common.domain.model.Entity;
import com.integra.common.domain.model.ResultWithDomainEvent;
import com.integra.programMngrMgmt.infrastructure.exceptionHandler.DefinedErrorCodes;
import lombok.ToString;

/**
 * ProgramManager
 */
@ToString
public class ProgramManager extends Entity {

    private enum Status {
        ACTIVE,
        NOT_ACTIVE,
        SUSPENDED,
    }

    private ProgramManagerId programManagerId;
    private String name;
    private Status status;

    protected ProgramManager() {
        super();
    }

    protected ProgramManager(
        ProgramManagerId aProgramManagerId,
        String aName,
        Status status
    ) {
        this();
        this.setProgramManagerId(aProgramManagerId);
        this.setName(aName);
        this.setStatus(status);
    }

    public static ResultWithDomainEvent<
        ProgramManager,
        ProgramManagerAdded
    > add(ProgramManagerId aProgramManagerId, String aName) {
        ProgramManager aProgramManager = new ProgramManager(
            aProgramManagerId,
            aName,
            Status.ACTIVE
        );
        return new ResultWithDomainEvent<>(
            aProgramManager,
            new ProgramManagerAdded(aProgramManager)
        );
    }

    public ProgramManagerId programManagerId() {
        return this.programManagerId;
    }

    public String name() {
        return this.name;
    }

    public Status status() {
        return this.status;
    }

    public ProgramManagerActivated activate() {
        this.setStatus(Status.ACTIVE);
        return new ProgramManagerActivated(
            new ProgramManager(this.programManagerId, this.name, this.status)
        );
    }

    public ProgramManagerDeactivated deactivate() {
        this.setStatus(Status.NOT_ACTIVE);
        return new ProgramManagerDeactivated(
            new ProgramManager(this.programManagerId, this.name, status)
        );
    }

    public ProgramManagerSuspended suspend() {
        this.setStatus(Status.SUSPENDED);
        return new ProgramManagerSuspended(this);
    }

    public Boolean isActive() {
        if (status == Status.ACTIVE) return true;
        else return false;
    }

    private void setProgramManagerId(ProgramManagerId aProgramManagerId) {
        this.assertArgumentNotNull(
                aProgramManagerId,
                DefinedErrorCodes.ErrorCodes.PM_ID_REQUIRED.toString()
            );
        this.programManagerId = aProgramManagerId;
    }

    private void setName(String aName) {
        this.assertArgumentNotEmpty(
                aName,
                DefinedErrorCodes.ErrorCodes.PM_NAME_REQUIRED.toString()
            );
        this.name = aName;
    }

    private void setStatus(Status aStatus) {
        this.assertArgumentNotNull(
                aStatus,
                DefinedErrorCodes.ErrorCodes.PM_STATUS_REQUIRED.toString()
            );
        this.status = aStatus;
    }
}
