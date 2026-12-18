package com.integra.customermgmt.domain.model.KYC.Person.Device.repository;

import com.integra.customermgmt.domain.model.KYC.Person.Device.entity.Device;

public interface DeviceRepository {

    void save(Device device);

    Boolean existsByProgramManagerIdAndPersonId(String programManagerId, String personId);

    Device findByProgramManagerIdAndPersonId(String programManagerId, String personId);
}
