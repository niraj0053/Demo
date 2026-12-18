package com.integra.customermgmt.domain.model.KYC.Person.Device.valueObject;

import com.integra.common.domain.model.ValueObject;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.Accessors;

@EqualsAndHashCode(callSuper = false)
@ToString
@Accessors(fluent = true, chain = false)
@Getter
public final class DeviceIdentity extends ValueObject {

    private final String id;
    private final String type;

    public DeviceIdentity(String id, String type) {
        validateId(id);
        validateType(type);
        this.id = id;
        this.type = type;
    }

    private void validateId(String id) {
        this.assertArgumentNotEmpty(
            id,
            DefinedErrorCodes.ErrorCodes.DEVICE_ID_REQUIRED.toString()
        );
        this.assertArgumentNotNull(
            id,
            DefinedErrorCodes.ErrorCodes.DEVICE_ID_REQUIRED.toString()
        );
        this.assertArgumentLength(
            id,
            1,
            100,
            DefinedErrorCodes.ErrorCodes.DEVICE_ID_LENGTH_MUST_BE_GRATER_THAN_1_OR_LESS_THAN_50.toString()
        );
    }

    private void validateType(String type) {
        this.assertArgumentNotEmpty(
            type,
            DefinedErrorCodes.ErrorCodes.DEVICE_TYPE_REQURIED.toString()
        );
        this.assertArgumentNotNull(
            type,
            DefinedErrorCodes.ErrorCodes.DEVICE_TYPE_REQURIED.toString()
        );
        this.assertArgumentLength(
            type,
            1,
            50,
            DefinedErrorCodes.ErrorCodes.DEVICE_TYPE_LENGTH_MUST_BE_GRATER_THAN_1_OR_LESS_THAN_50.toString()
        );
    }
}
