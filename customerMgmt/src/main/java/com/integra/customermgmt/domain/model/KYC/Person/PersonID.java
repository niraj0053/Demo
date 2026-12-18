package com.integra.customermgmt.domain.model.KYC.Person;

import com.integra.common.domain.model.AbstractId;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;

/**
 * PersonID
 */
public final class PersonID extends AbstractId {

    protected PersonID() {
        super();
    }

    public PersonID(String anId) {
        super(anId == null ? null : anId.trim());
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
                DefinedErrorCodes.ErrorCodes.PERSON_ID_REQUIRED.toString());
        this.assertArgumentLength(
                anId,
                1,
                50,
                DefinedErrorCodes.ErrorCodes.PERSON_ID_LENGTH_MUST_BE_GRATER_THAN_1_OR_LESS_THAN_50.toString());
        this.assertArgumentTrue(
                anId.matches("^\\S+$"),
                DefinedErrorCodes.ErrorCodes.PERSON_ID_SHOULD_NOT_CONTAIN_SPACES.toString());

    }
}
