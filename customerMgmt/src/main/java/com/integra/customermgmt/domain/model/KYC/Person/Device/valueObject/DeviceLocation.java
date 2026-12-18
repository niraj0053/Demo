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
public final class DeviceLocation extends ValueObject {

    private final String geocode;
    private final String location;
    private final String ip;
    private final String isp;

    public DeviceLocation(String geocode, String location, String ip, String isp) {
        validateGeocde(geocode);
        validateLocation(location);
        validateIp(ip);
        validateIsp(isp);
        this.geocode = geocode;
        this.location = location;
        this.ip = ip;
        this.isp = isp;
    }

    private void validateGeocde(String geocode) {
        this.assertArgumentNotEmpty(
            geocode,
            DefinedErrorCodes.ErrorCodes.DEVICE_GEOCODE_REQUIRED.toString()
        );
        this.assertArgumentNotNull(
            geocode,
            DefinedErrorCodes.ErrorCodes.DEVICE_GEOCODE_REQUIRED.toString()
        );
        
    }

    private void validateLocation(String location) {
        this.assertArgumentNotEmpty(
            location,
            DefinedErrorCodes.ErrorCodes.DEVICE_LOCATION_REQUIRED.toString()
        );
        this.assertArgumentNotNull(
            location,
            DefinedErrorCodes.ErrorCodes.DEVICE_LOCATION_REQUIRED.toString()
        );
       
    }

    private void validateIp(String ip) {
        this.assertArgumentNotEmpty(
            ip,
            DefinedErrorCodes.ErrorCodes.DEVICE_IP_REQUIRED.toString()
        );
        this.assertArgumentNotNull(
            ip,
            DefinedErrorCodes.ErrorCodes.DEVICE_IP_REQUIRED.toString()
        );
       
    }

    private void validateIsp(String isp) {
        this.assertArgumentNotEmpty(
            isp,
            DefinedErrorCodes.ErrorCodes.DEVICE_ISP_REQUIRED.toString()
        );
        this.assertArgumentNotNull(
            isp,
            DefinedErrorCodes.ErrorCodes.DEVICE_ISP_REQUIRED.toString()
        );
       
    }
}
