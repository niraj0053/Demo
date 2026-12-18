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
public final class ThirdPartyDeviceMapperType extends ValueObject {

    public enum Provider {
        CSO
    }

    private final Provider provider;

    public ThirdPartyDeviceMapperType(Provider provider) {
        this.assertArgumentNotNull(
            provider,
            DefinedErrorCodes.ErrorCodes.DEVICE_ID_PROVIDER_REQUIRED.toString()
        );
        this.provider = provider;
    }

    public String providerAsString() {
        return this.provider.toString();
    }

    public static ThirdPartyDeviceMapperType defaultDeviceIdProvider() {
        return new ThirdPartyDeviceMapperType(Provider.CSO);
    }
}
