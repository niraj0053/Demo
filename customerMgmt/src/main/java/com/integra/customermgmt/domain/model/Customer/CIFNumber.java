package com.integra.customermgmt.domain.model.Customer;

import com.integra.common.domain.model.AbstractId;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;

/**
 * CIFNumber
 */
public class CIFNumber extends AbstractId {

    protected CIFNumber() {
        super();
    }

    public CIFNumber(String anId) {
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
                DefinedErrorCodes.ErrorCodes.CIF_NUMBER_REQUIRED.toString()
            );

        this.assertArgumentLength(
                anId,
                1,
                50,
                DefinedErrorCodes.ErrorCodes.CIF_NUMBER_LENGTH_MUST_BE_GRATER_THAN_1_OR_LESS_THAN_50.toString()
            );
    }
}
