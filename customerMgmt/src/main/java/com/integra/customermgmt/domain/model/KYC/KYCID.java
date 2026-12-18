package com.integra.customermgmt.domain.model.KYC;

import com.integra.common.domain.model.AbstractId;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;

/**
 * KYCID
 */
public class KYCID extends AbstractId {

    protected KYCID() {
        super();
    }

    public KYCID(String anId) {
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
        this.assertArgumentNotNull(
                anId,
                DefinedErrorCodes.ErrorCodes.KYC_ID_REQUIRED.toString()
            );
        this.assertArgumentLength(
                anId,
                1,
                50,
                DefinedErrorCodes.ErrorCodes.KYC_ID_LENGTH_MUST_BE_GRATER_THAN_1_OR_LESS_THAN_50.toString()
            );
    }
}
