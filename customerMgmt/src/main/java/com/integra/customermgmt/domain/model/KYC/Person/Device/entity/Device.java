package com.integra.customermgmt.domain.model.KYC.Person.Device.entity;

import com.integra.common.domain.model.Entity;
import com.integra.common.domain.model.ResultWithDomainEvent;
import com.integra.customermgmt.domain.model.ProgramManagerId;
import com.integra.customermgmt.domain.model.KYC.MobileNumber;
import com.integra.customermgmt.domain.model.KYC.Person.PersonID;
import com.integra.customermgmt.domain.model.KYC.Person.Device.event.PersonDeviceAddedEvent;
import com.integra.customermgmt.domain.model.KYC.Person.Device.event.PersonDeviceUpdatedEvent;
import com.integra.customermgmt.domain.model.KYC.Person.Device.id.DeviceId;
import com.integra.customermgmt.domain.model.KYC.Person.Device.valueObject.*;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.Accessors;
import java.util.Date;

@ToString
@Accessors(fluent = true, chain = false)
@Getter
public class Device extends Entity {

    private DeviceId deviceId;
    private PersonID personId;
    private MobileNumber mobileNumber;
    private ProgramManagerId programManagerId;
    private DeviceIdentity deviceIdentity;
    private DeviceLocation deviceLocation;
    private DeviceOperatingSystem deviceOperatingSystem;
    private DeviceHardware deviceHardware;
    private DeviceApplication deviceApplication;
    private DeviceStatus status;
    private String transactionId;
    private final Date createdAt;

    protected Device(
            PersonID personId,
            MobileNumber mobileNumber,
            ProgramManagerId programManagerId,
            DeviceIdentity deviceIdentity,
            DeviceLocation deviceLocation,
            DeviceOperatingSystem deviceOperatingSystem,
            DeviceHardware deviceHardware,
            DeviceApplication deviceApplication,
            DeviceStatus status,
            String transactionId) {
        super();
        this.setPersonId(personId);
        this.setDeviceIdentity(deviceIdentity);
        this.setDeviceId(personId, deviceIdentity);
        this.setMobileNumber(mobileNumber);
        this.setProgramManagerId(programManagerId);
        this.setDeviceLocation(deviceLocation);
        this.setDeviceOperatingSystem(deviceOperatingSystem);
        this.setDeviceHardware(deviceHardware);
        this.setDeviceApplication(deviceApplication);
        this.setStatus(status);
        this.setTransactionId(transactionId);
        this.createdAt = new Date();
    }

    public static ResultWithDomainEvent<Device, PersonDeviceAddedEvent> create(
            PersonID personId,
            MobileNumber mobileNumber,
            ProgramManagerId programManagerId,
            DeviceIdentity deviceIdentity,
            DeviceLocation deviceLocation,
            DeviceOperatingSystem deviceOperatingSystem,
            DeviceHardware deviceHardware,
            DeviceApplication deviceApplication,
            DeviceStatus status,
            String transactionId) {

        Device device = new Device(
                personId,
                mobileNumber,
                programManagerId,
                deviceIdentity,
                deviceLocation,
                deviceOperatingSystem,
                deviceHardware,
                deviceApplication,
                status,
                transactionId
        );

        PersonDeviceAddedEvent event = new PersonDeviceAddedEvent(device);

        return new ResultWithDomainEvent<>(device, event);
    }

    public PersonDeviceUpdatedEvent updateDevice(
            DeviceIdentity newDeviceIdentity,
            DeviceLocation newLocation,
            DeviceOperatingSystem newOperatingSystem,
            DeviceHardware newHardware,
            DeviceApplication newApplication,
            DeviceStatus newStatus,
            String newTransactionId) {
        this.updateDeviceIdentity(newDeviceIdentity);
        this.updateLocation(newLocation);
        this.updateOperatingSystem(newOperatingSystem);
        this.updateHardware(newHardware);
        this.updateApplication(newApplication);
        this.updateStatus(newStatus);
        this.updateTransactionId(newTransactionId);
        return new PersonDeviceUpdatedEvent(this);
    }

    private void updateDeviceIdentity(DeviceIdentity newDeviceIdentity) {
        this.setDeviceIdentity(newDeviceIdentity);
        this.setDeviceId(this.personId, newDeviceIdentity);
    }

    private void updateLocation(DeviceLocation newLocation) {
        this.setDeviceLocation(newLocation);
    }

    private void updateOperatingSystem(DeviceOperatingSystem newOperatingSystem) {
        this.setDeviceOperatingSystem(newOperatingSystem);
    }

    private void updateHardware(DeviceHardware newHardware) {
        this.setDeviceHardware(newHardware);
    }

    private void updateApplication(DeviceApplication newApplication) {
        this.setDeviceApplication(newApplication);
    }

    private void updateStatus(DeviceStatus newStatus) {
        this.setStatus(newStatus);
    }

    private void updateTransactionId(String newTransactionId) {
        this.setTransactionId(newTransactionId);
    }

   

    private void setDeviceId(PersonID aPersonId, DeviceIdentity aDeviceIdentity) {
        this.assertArgumentNotNull(
            aPersonId,
            DefinedErrorCodes.ErrorCodes.PERSON_ID_REQUIRED.toString()
        );
        this.assertArgumentNotNull(
            aDeviceIdentity,
            DefinedErrorCodes.ErrorCodes.DEVICE_IDENTITY_REQURIED.toString()
        );
        String generatedId = aDeviceIdentity.id() + "_" + aPersonId.id();
        this.deviceId = new DeviceId(generatedId);
    }

    private void setPersonId(PersonID aPersonId) {
        this.assertArgumentNotNull(
            aPersonId,
            DefinedErrorCodes.ErrorCodes.PERSON_ID_REQUIRED.toString()
        );
        this.personId = aPersonId;
    }

    private void setMobileNumber(MobileNumber aMobileNumber) {
        this.assertArgumentNotNull(
            aMobileNumber,
            DefinedErrorCodes.ErrorCodes.MOBILE_REQUIRED.toString()
        );
        this.mobileNumber = aMobileNumber;
    }

    private void setProgramManagerId(ProgramManagerId aProgramManagerId) {
        this.assertArgumentNotNull(
            aProgramManagerId,
            DefinedErrorCodes.ErrorCodes.PROGRAM_MANAGER_ID_REQUIRED.toString()
        );
        this.programManagerId = aProgramManagerId;
    }

    private void setDeviceIdentity(DeviceIdentity aDeviceIdentity) {
        this.assertArgumentNotNull(
            aDeviceIdentity,
            DefinedErrorCodes.ErrorCodes.DEVICE_IDENTITY_REQURIED.toString()
        );
        this.deviceIdentity = aDeviceIdentity;
    }

    private void setDeviceLocation(DeviceLocation aDeviceLocation) {
        this.assertArgumentNotNull(
            aDeviceLocation,
            DefinedErrorCodes.ErrorCodes.DEVICE_LOCATION_REQUIRED.toString()
        );
        this.deviceLocation = aDeviceLocation;
    }

    private void setDeviceOperatingSystem(DeviceOperatingSystem aDeviceOperatingSystem) {
       
        this.deviceOperatingSystem = aDeviceOperatingSystem;
    }

    private void setDeviceHardware(DeviceHardware aDeviceHardware) {
        
        this.deviceHardware = aDeviceHardware;
    }

    private void setDeviceApplication(DeviceApplication aDeviceApplication) {
        
        this.deviceApplication = aDeviceApplication;
    }

    private void setStatus(DeviceStatus aStatus) {
        this.assertArgumentNotNull(
            aStatus,
            DefinedErrorCodes.ErrorCodes.DEVICE_STATUS_REQUIRED.toString()
        );
        this.status = aStatus;
    }

    private void setTransactionId(String aTransactionId) {
        this.assertArgumentNotNull(
            aTransactionId,
            DefinedErrorCodes.ErrorCodes.TRANSACTION_ID_REQUIRED.toString()
        );
        this.transactionId = aTransactionId;
    }
}
