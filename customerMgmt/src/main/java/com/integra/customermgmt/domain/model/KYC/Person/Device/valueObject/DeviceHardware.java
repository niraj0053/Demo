package com.integra.customermgmt.domain.model.KYC.Person.Device.valueObject;

import com.integra.common.domain.model.ValueObject;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.Accessors;

@EqualsAndHashCode(callSuper = false)
@ToString
@Accessors(fluent = true, chain = false)
@Getter
public final class DeviceHardware extends ValueObject {

    private final String manufacturer;
    private final String model;

    public DeviceHardware(String manufacturer, String model) {
      
        this.manufacturer = manufacturer;
        this.model = model;
    }

   
}
