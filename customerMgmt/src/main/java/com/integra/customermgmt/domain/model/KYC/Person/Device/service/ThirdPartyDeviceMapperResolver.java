package com.integra.customermgmt.domain.model.KYC.Person.Device.service;

import com.integra.common.AssertionConcern;
import com.integra.customermgmt.domain.model.KYC.Person.Device.valueObject.ThirdPartyDeviceMapperType;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class ThirdPartyDeviceMapperResolver extends AssertionConcern {

    private final Map<String, ThirdPartyDeviceMapper> strategies;

    public ThirdPartyDeviceMapperResolver(Map<String, ThirdPartyDeviceMapper> strategies) {
        this.strategies = strategies;
    }

    public ThirdPartyDeviceMapper resolve(ThirdPartyDeviceMapperType type) {
        this.assertArgumentNotNull(
            type,
            DefinedErrorCodes.ErrorCodes.DEVICE_ID_PROVIDER_REQUIRED.toString()
        );

        ThirdPartyDeviceMapper strategy = strategies.get(type.providerAsString());

        this.assertArgumentNotNull(
            strategy,
            DefinedErrorCodes.ErrorCodes.DEVICE_ID_PROVIDER_REQUIRED.toString()
        );

        return strategy;
    }
}
