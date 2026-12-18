package com.integra.customermgmt.domain.model.KYC.Person.Device.valueObject;

import org.apache.commons.lang3.EnumUtils;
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
public final class DeviceStatus extends ValueObject {

    private enum Status {
        ACTIVE,
        BLOCKED,
        INACTIVE;
    }

    private final Status status;

    public DeviceStatus(Status aStatus) {
        this.assertArgumentNotNull(
            aStatus,
            DefinedErrorCodes.ErrorCodes.DEVICE_STATUS_REQUIRED.toString()
        );
        this.status = aStatus;
    }

    public DeviceStatus(String aStatusValue) {
        this.assertArgumentNotNull(
            aStatusValue,
            DefinedErrorCodes.ErrorCodes.DEVICE_STATUS_REQUIRED.toString()
        );
        this.assertArgumentNotEmpty(
            aStatusValue,
            DefinedErrorCodes.ErrorCodes.DEVICE_STATUS_REQUIRED.toString()
        );

        if (!isValidStatus(aStatusValue)) {
            throw new IllegalArgumentException(
                DefinedErrorCodes.ErrorCodes.DEVICE_STATUS_NOT_FOUND.toString()
            );
        }

        this.status = Status.valueOf(aStatusValue.toUpperCase());
    }

    public static boolean isValidStatus(String statusValue) {
        if (statusValue == null) {
            return false;
        }
        return EnumUtils.isValidEnum(Status.class, statusValue.toUpperCase());
    }

    public boolean isActive() {
        return this.status == Status.ACTIVE;
    }

    public boolean isBlocked() {
        return this.status == Status.BLOCKED;
    }

    public boolean isInactive() {
        return this.status == Status.INACTIVE;
    }

    public String statusAsString() {
        return this.status.name();
    }

    public static DeviceStatus active() {
        return new DeviceStatus(Status.ACTIVE);
    }

    public static DeviceStatus blocked() {
        return new DeviceStatus(Status.BLOCKED);
    }

    public static DeviceStatus inactive() {
        return new DeviceStatus(Status.INACTIVE);
    }
}