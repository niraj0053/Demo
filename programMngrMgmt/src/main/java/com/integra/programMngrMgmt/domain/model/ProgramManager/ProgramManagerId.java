package com.integra.programMngrMgmt.domain.model.ProgramManager;

import com.integra.common.domain.model.AbstractId;
import com.integra.programMngrMgmt.infrastructure.exceptionHandler.DefinedErrorCodes;

/**
 * ProgramManagerId
 */
public class ProgramManagerId extends AbstractId {

    protected ProgramManagerId() {
        super();
    }

    public ProgramManagerId(String anId) {
        super(anId);
    }

    @Override
    protected int hashOddValue() {
        return 83811;
    }

    @Override
    protected int hashPrimeValue() {
        return 263;
    }

    @Override
    protected void validateId(String anId) {
        this.assertArgumentNotEmpty(
                anId,
                DefinedErrorCodes.ErrorCodes.PM_ID_REQUIRED.toString()
            );

        this.assertArgumentLength(
                anId,
                1,
                50,
                DefinedErrorCodes.ErrorCodes.PM_LENGTH_MUST_BE_LESS_THAN_50.toString()
            );
    }
}
