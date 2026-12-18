package com.integra.customermgmt.domain.model.KYC.Person.Device.service;

import com.integra.customermgmt.domain.model.KYC.Person.Device.entity.Device;
import com.integra.customermgmt.domain.model.KYC.Person.Device.id.DeviceId;

public interface ThirdPartyDeviceMapper {

    DeviceId map(Device device);
}
