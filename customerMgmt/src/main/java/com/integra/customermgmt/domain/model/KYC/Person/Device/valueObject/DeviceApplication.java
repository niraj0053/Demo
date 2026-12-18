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
public final class DeviceApplication extends ValueObject {

    private final String app;
    private final String packageName;
    private final String mVersion;
    private final String capability;

    public DeviceApplication(String app, String packageName, String mVersion, String capability) {
        
        this.app = app;
        this.packageName = packageName;
        this.mVersion = mVersion;
        this.capability = capability;
    }

   
}
