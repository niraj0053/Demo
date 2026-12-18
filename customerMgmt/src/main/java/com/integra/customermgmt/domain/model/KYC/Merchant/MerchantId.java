package com.integra.customermgmt.domain.model.KYC.Merchant;

import com.integra.common.domain.model.AbstractId;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;

/**
 * MerchantId
 */
public class MerchantId extends AbstractId {

    protected MerchantId() {
        super();
    }

    public MerchantId(String anId) {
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
                DefinedErrorCodes.ErrorCodes.MERCHANT_ID_REQUIRED.toString()
            );

        this.assertArgumentLength(
                anId,
                1,
                50,
                DefinedErrorCodes.ErrorCodes.MERCHANT_ID_LENGTH_MUST_BE_GRATER_THAN_1_OR_LESS_THAN_50.toString()
            );
    }
}
