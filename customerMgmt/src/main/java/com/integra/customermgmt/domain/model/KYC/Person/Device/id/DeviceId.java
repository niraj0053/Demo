package com.integra.customermgmt.domain.model.KYC.Person.Device.id;

import com.integra.common.domain.model.AbstractId;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;

public class DeviceId extends AbstractId {

    protected DeviceId() {
        super();
    }

    public DeviceId(String anId) {
        super(anId);
    }

    @Override
    protected int hashOddValue() {
        return 83813;
    }

    @Override
    protected int hashPrimeValue() {
        return 269;
    }

    @Override
    protected void validateId(String anId) {
        this.assertArgumentNotEmpty(
            anId,
            DefinedErrorCodes.ErrorCodes.DEVICE_ID_REQUIRED.toString()
        );
        this.assertArgumentNotNull(
            anId,
            DefinedErrorCodes.ErrorCodes.DEVICE_ID_REQUIRED.toString()
        );
        this.assertArgumentLength(
            anId,
            1,
            50,
            DefinedErrorCodes.ErrorCodes.DEVICE_ID_LENGTH_MUST_BE_GRATER_THAN_1_OR_LESS_THAN_50.toString()
        );
    }
}
