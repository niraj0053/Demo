package com.integra.customermgmt.domain.model.KYC.CustomFields;

import com.integra.common.domain.model.AbstractId;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;

/**
 * PoolAccountId
 */
public class CustomFieldId extends AbstractId {

    protected CustomFieldId() {
        super();
    }

    public CustomFieldId(String anId) {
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
                DefinedErrorCodes.ErrorCodes.CUSTOM_FIELD_ID_REQUIRED.toString()
            );
        this.assertArgumentLength(
                anId,
                1,
                50,
                DefinedErrorCodes.ErrorCodes.CUSTOM_FIELD_ID_LENGTH_MUST_BE_GRATER_THAN_1_OR_LESS_THAN_50.toString()
            );
    }
}
