package com.integra.customermgmt.application.KYC.Person.Device.Command;

import com.integra.common.domain.model.Command;
import io.micrometer.common.lang.NonNull;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.NoArgsConstructor;
import lombok.ToString;

@ToString
@NoArgsConstructor
public class UpdateDeviceCommand extends Command {

    @NotEmpty
    @NonNull
    @Schema(example = "person-001")
    public String personId;

    @NotEmpty
    @NonNull
    @Schema(example = "ibkart")
    public String programManagerId;

    @NotEmpty
    @NonNull
    @Schema(example = "device-id-001")
    public String deviceIdentityId;

    @NotEmpty
    @NonNull
    @Schema(example = "MOBILE")
    public String deviceIdentityType;

    @Schema(example = "12.9716,77.5946")
    public String geocode;

    @Schema(example = "Bangalore")
    public String location;

    @Schema(example = "192.168.1.1")
    public String ip;

    @Schema(example = "Airtel")
    public String isp;

    @Schema(example = "Android")
    public String os;

    @Schema(example = "13.0")
    public String osVersion;

    @Schema(example = "Samsung")
    public String manufacturer;

    @Schema(example = "Galaxy S23")
    public String model;

    @Schema(example = "iWalletX")
    public String app;

    @Schema(example = "com.integra.iwalletx")
    public String packageName;

    @Schema(example = "1.0.0")
    public String mVersion;

    @Schema(example = "FULL")
    public String capability;

    @Schema(example = "ACTIVE")
    public String status;

    public UpdateDeviceCommand(
            String personId,
            String programManagerId,
            String deviceIdentityId,
            String deviceIdentityType,
            String geocode,
            String location,
            String ip,
            String isp,
            String os,
            String osVersion,
            String manufacturer,
            String model,
            String app,
            String packageName,
            String mVersion,
            String capability,
            String status) {
        this.personId = personId;
        this.programManagerId = programManagerId;
        this.deviceIdentityId = deviceIdentityId;
        this.deviceIdentityType = deviceIdentityType;
        this.geocode = geocode;
        this.location = location;
        this.ip = ip;
        this.isp = isp;
        this.os = os;
        this.osVersion = osVersion;
        this.manufacturer = manufacturer;
        this.model = model;
        this.app = app;
        this.packageName = packageName;
        this.mVersion = mVersion;
        this.capability = capability;
        this.status = status;
    }
}
