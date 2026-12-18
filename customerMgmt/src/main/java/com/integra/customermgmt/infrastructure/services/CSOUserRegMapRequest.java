package com.integra.customermgmt.infrastructure.services;


import com.integra.customermgmt.domain.model.KYC.Person.Device.entity.Device;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CSOUserRegMapRequest {

    private String msgId;
    private String orgId;
    private String payerName;
    private String payerType;
    private String mobile;
    private String deviceId;
    private Device device;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Device {
        private String deviceId;
        private String id;
        private String type;
        private String geocode;
        private String location;
        private String ip;
        private String isp;
        private String os;
        private String osVersion;
        private String manufacturer;
        private String model;
        private String app;
        private String packageName;
        private String mVersion;
        private String capability;
    }

 

    public static CSOUserRegMapRequest from(
            com.integra.customermgmt.domain.model.KYC.Person.Device.entity.Device device) {
        return CSOUserRegMapRequest.builder()
                .msgId(device.transactionId())
                .orgId(device.programManagerId().id())
                .payerName(device.personId().id())
                .payerType("person")
                .mobile(device.mobileNumber().number())
                .deviceId(device.deviceId().id())
                .device(Device.builder()
                        .deviceId(device.deviceId().id())
                        .id(device.deviceIdentity().id())
                        .type(device.deviceIdentity().type())
                        .geocode(device.deviceLocation().geocode())
                        .location(device.deviceLocation().location())
                        .ip(device.deviceLocation().ip())
                        .isp(device.deviceLocation().isp())
                        .os(device.deviceOperatingSystem().os())
                        .osVersion(device.deviceOperatingSystem().osVersion())
                        .manufacturer(device.deviceHardware().manufacturer())
                        .model(device.deviceHardware().model())
                        .app(device.deviceApplication().app())
                        .packageName(device.deviceApplication().packageName())
                        .mVersion(device.deviceApplication().mVersion())
                        .capability(device.deviceApplication().capability())
                        .build())
                .build();
    }
}
