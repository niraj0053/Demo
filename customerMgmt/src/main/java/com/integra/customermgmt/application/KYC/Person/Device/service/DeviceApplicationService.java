package com.integra.customermgmt.application.KYC.Person.Device.service;

import com.integra.common.AssertionConcern;
import com.integra.common.notification.NotificationPublisher;
import com.integra.customermgmt.application.KYC.Person.Device.Command.RegisterDeviceCommand;
import com.integra.customermgmt.application.KYC.Person.Device.Command.UpdateDeviceCommand;
import com.integra.customermgmt.domain.model.DomainConfiguration.ProgramMngrDomainConfig.ProgramMngrDomainConfig;
import com.integra.customermgmt.domain.model.DomainConfiguration.ProgramMngrDomainConfig.ProgramMngrDomainConfigurationRepository;
import com.integra.customermgmt.domain.model.KYC.MobileNumber;
import com.integra.customermgmt.domain.model.KYC.Person.Person;
import com.integra.customermgmt.domain.model.KYC.Person.PersonID;
import com.integra.customermgmt.domain.model.KYC.Person.PersonRepository;
import com.integra.customermgmt.domain.model.KYC.Person.Device.entity.Device;
import com.integra.customermgmt.domain.model.KYC.Person.Device.event.PersonDeviceAddedEvent;
import com.integra.customermgmt.domain.model.KYC.Person.Device.event.PersonDeviceUpdatedEvent;
import com.integra.customermgmt.domain.model.KYC.Person.Device.repository.DeviceRepository;
import com.integra.customermgmt.domain.model.KYC.Person.Device.service.ThirdPartyDeviceMapperResolver;
import com.integra.customermgmt.domain.model.KYC.Person.Device.service.ThirdPartyDeviceMapper;
import com.integra.customermgmt.domain.model.KYC.Person.Device.valueObject.*;
import com.integra.customermgmt.domain.model.ProgramManagerId;
import com.integra.customermgmt.domain.model.ProgramManagerService;
import com.integra.common.domain.model.ResultWithDomainEvent;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;
import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeviceApplicationService extends AssertionConcern {

    private final ProgramManagerService programManagerService;
    private final PersonRepository personRepository;
    private final ProgramMngrDomainConfigurationRepository programMngrDomainConfigurationRepository;
    private final ThirdPartyDeviceMapperResolver strategyResolver;
    private final DeviceRepository deviceRepository;
    private final NotificationPublisher notificationPublisher;

    public DeviceApplicationService(
            ProgramManagerService programManagerService,
            PersonRepository personRepository,
            ProgramMngrDomainConfigurationRepository programMngrDomainConfigurationRepository,
            ThirdPartyDeviceMapperResolver strategyResolver,
            DeviceRepository deviceRepository,
            NotificationPublisher notificationPublisher) {
        this.programManagerService = programManagerService;
        this.personRepository = personRepository;
        this.programMngrDomainConfigurationRepository = programMngrDomainConfigurationRepository;
        this.strategyResolver = strategyResolver;
        this.deviceRepository = deviceRepository;
        this.notificationPublisher = notificationPublisher;
    }

    @Transactional
    public void register(RegisterDeviceCommand command) {
        ProgramManagerId programManagerId = new ProgramManagerId(command.programManagerId);
        PersonID personId = new PersonID(command.personId);

        Boolean isProgramManagerActive = programManagerService.isActive(programManagerId);
        this.assertStateTrue(
            isProgramManagerActive,
            DefinedErrorCodes.ErrorCodes.PM_NOT_ACTIVE.toString()
        );

        Boolean isPersonExists = personRepository.existsByProgramManagerIdAndPersonId(
            programManagerId.id(),
            personId.id()
        );
        this.assertElementExists(
            isPersonExists,
            DefinedErrorCodes.ErrorCodes.PERSON_NOT_EXISTS.toString()
        );

        Person person = personRepository.getPersonByPersonIDAndProgramManagerId(
            personId,
            programManagerId
        );

        Boolean isPersonActive = person.currentStatus().isActive();
        this.assertStateTrue(
            isPersonActive,
            DefinedErrorCodes.ErrorCodes.PERSON_NOT_ACTIVE.toString()
        );

        Boolean isDeviceExists = deviceRepository.existsByProgramManagerIdAndPersonId(
            programManagerId.id(),
            personId.id()
        );
        this.assertElementNotExists(
            isDeviceExists,
            DefinedErrorCodes.ErrorCodes.DEVICE_ALREADY_EXIST.toString()
        );


        MobileNumber mobileNumber = person.contactInformation().mobileNumber();

        DeviceIdentity deviceIdentity = new DeviceIdentity(
            command.deviceIdentityId,
            command.deviceIdentityType
        );

        DeviceLocation deviceLocation = new DeviceLocation(
            command.geocode,
            command.location,
            command.ip,
            command.isp
        );

        DeviceOperatingSystem deviceOperatingSystem = new DeviceOperatingSystem(
            command.os,
            command.osVersion
        );

        DeviceHardware deviceHardware = new DeviceHardware(
            command.manufacturer,
            command.model
        );
        
        DeviceApplication deviceApplication = new DeviceApplication(
            command.app,
            command.packageName,
            command.mVersion,
            command.capability
        );

        ResultWithDomainEvent<Device, PersonDeviceAddedEvent> rwe = Device.create(
            personId,
            mobileNumber,
            programManagerId,
            deviceIdentity,
            deviceLocation,
            deviceOperatingSystem,
            deviceHardware,
            deviceApplication,
            DeviceStatus.active(),
            command.transactionId
        );

        Boolean isPmDomainConfigExists = programMngrDomainConfigurationRepository
            .isExistsByProgramMngrId(programManagerId.id());
        this.assertElementExists(
            isPmDomainConfigExists,
            DefinedErrorCodes.ErrorCodes.PM_DOMAIN_CONFIG_NOT_PRESENT.toString()
        );

        ProgramMngrDomainConfig config = programMngrDomainConfigurationRepository
            .findKycConfigurationByProgramMngrId(programManagerId.id());

        if (config.thirdPartyDeviceMapperEnabled()) {
            ThirdPartyDeviceMapperType deviceIdGeneratorType = config.deviceIdGeneratorType();
            ThirdPartyDeviceMapper generator = strategyResolver.resolve(deviceIdGeneratorType);
            generator.map(rwe.result);
        }

       
        notificationPublisher.publish(rwe.event, command);
        deviceRepository.save(rwe.result);
      
    }

    @Transactional
    public void updateDevice(UpdateDeviceCommand command) {
        ProgramManagerId programManagerId = new ProgramManagerId(command.programManagerId);
        PersonID personId = new PersonID(command.personId);

        Boolean isProgramManagerActive = programManagerService.isActive(programManagerId);
        this.assertStateTrue(
            isProgramManagerActive,
            DefinedErrorCodes.ErrorCodes.PM_NOT_ACTIVE.toString()
        );

        Boolean isPersonExists = personRepository.existsByProgramManagerIdAndPersonId(
            programManagerId.id(),
            personId.id()
        );
        this.assertElementExists(
            isPersonExists,
            DefinedErrorCodes.ErrorCodes.PERSON_NOT_EXISTS.toString()
        );

        Boolean isDeviceExists = deviceRepository.existsByProgramManagerIdAndPersonId(
            programManagerId.id(),
            personId.id()
        );
        this.assertElementExists(
            isDeviceExists,
            DefinedErrorCodes.ErrorCodes.DEVICE_REQUIRED.toString()
        );

        Device device = deviceRepository.findByProgramManagerIdAndPersonId(
            programManagerId.id(),
            personId.id()
        );

        DeviceIdentity newDeviceIdentity = new DeviceIdentity(
            command.deviceIdentityId,
            command.deviceIdentityType
        );

        DeviceLocation newLocation = new DeviceLocation(
            command.geocode,
            command.location,
            command.ip,
            command.isp
        );

        DeviceOperatingSystem newOs = new DeviceOperatingSystem(
            command.os,
            command.osVersion
        );

        DeviceHardware newHardware = new DeviceHardware(
            command.manufacturer,
            command.model
        );

        DeviceApplication newApp = new DeviceApplication(
            command.app,
            command.packageName,
            command.mVersion,
            command.capability
        );

        DeviceStatus newStatus = new DeviceStatus(command.status);

        PersonDeviceUpdatedEvent event = device.updateDevice(
            newDeviceIdentity,
            newLocation,
            newOs,
            newHardware,
            newApp,
            newStatus,
            command.transactionId
        );

        Boolean isPmDomainConfigExists = programMngrDomainConfigurationRepository
            .isExistsByProgramMngrId(programManagerId.id());
        this.assertElementExists(
            isPmDomainConfigExists,
            DefinedErrorCodes.ErrorCodes.PM_DOMAIN_CONFIG_NOT_PRESENT.toString()
        );

        ProgramMngrDomainConfig config = programMngrDomainConfigurationRepository
            .findKycConfigurationByProgramMngrId(programManagerId.id());

        if (config.thirdPartyDeviceMapperEnabled()) {
            ThirdPartyDeviceMapperType deviceIdGeneratorType = config.deviceIdGeneratorType();
            ThirdPartyDeviceMapper generator = strategyResolver.resolve(deviceIdGeneratorType);
            generator.map(device);
        }

        notificationPublisher.publish(event, command);
        deviceRepository.save(device);
        
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getDeviceDetailsAsMap(
            String personId,
            String programManagerId) {
        ProgramManagerId pmId = new ProgramManagerId(programManagerId);
        PersonID pId = new PersonID(personId);

        Boolean isProgramManagerActive = programManagerService.isActive(pmId);
        this.assertStateTrue(
            isProgramManagerActive,
            DefinedErrorCodes.ErrorCodes.PM_NOT_ACTIVE.toString()
        );

        Boolean isPersonExists = personRepository.existsByProgramManagerIdAndPersonId(
            pmId.id(),
            pId.id()
        );
        this.assertElementExists(
            isPersonExists,
            DefinedErrorCodes.ErrorCodes.PERSON_NOT_EXISTS.toString()
        );

        Boolean isDeviceExists = deviceRepository.existsByProgramManagerIdAndPersonId(
            pmId.id(),
            pId.id()
        );
        this.assertElementExists(
            isDeviceExists,
            DefinedErrorCodes.ErrorCodes.DEVICE_REQUIRED.toString()
        );

        Device device = deviceRepository.findByProgramManagerIdAndPersonId(
            pmId.id(),
            pId.id()
        );

        Map<String, Object> deviceDetailsMap = new HashMap<>();
        deviceDetailsMap.put("deviceId", device.deviceId().id());
        deviceDetailsMap.put("personId", device.personId().id());
        deviceDetailsMap.put("mobileNumber", device.mobileNumber().number());
        deviceDetailsMap.put("programManagerId", device.programManagerId().id());
        deviceDetailsMap.put("deviceIdentityId", device.deviceIdentity().id());
        deviceDetailsMap.put("deviceIdentityType", device.deviceIdentity().type());
        deviceDetailsMap.put("location", device.deviceLocation().location());
        deviceDetailsMap.put("geocode", device.deviceLocation().geocode());
        deviceDetailsMap.put("ip", device.deviceLocation().ip());
        deviceDetailsMap.put("isp", device.deviceLocation().isp());
        deviceDetailsMap.put("os", device.deviceOperatingSystem().os());
        deviceDetailsMap.put("osVersion", device.deviceOperatingSystem().osVersion());
        deviceDetailsMap.put("manufacturer", device.deviceHardware().manufacturer());
        deviceDetailsMap.put("model", device.deviceHardware().model());
        deviceDetailsMap.put("app", device.deviceApplication().app());
        deviceDetailsMap.put("packageName", device.deviceApplication().packageName());
        deviceDetailsMap.put("version", device.deviceApplication().mVersion());
        deviceDetailsMap.put("capability", device.deviceApplication().capability());
        deviceDetailsMap.put("status", device.status().toString());
        deviceDetailsMap.put("transactionId", device.transactionId());

        return deviceDetailsMap;
    }

    @Transactional(readOnly = true)
    public Boolean deviceExists(String personId, String programManagerId) {
        ProgramManagerId pmId = new ProgramManagerId(programManagerId);
        PersonID pId = new PersonID(personId);

        Boolean isProgramManagerActive = programManagerService.isActive(pmId);
        this.assertStateTrue(
            isProgramManagerActive,
            DefinedErrorCodes.ErrorCodes.PM_NOT_ACTIVE.toString()
        );

        Boolean isPersonExists = personRepository.existsByProgramManagerIdAndPersonId(
            pmId.id(),
            pId.id()
        );
        this.assertElementExists(
            isPersonExists,
            DefinedErrorCodes.ErrorCodes.PERSON_NOT_EXISTS.toString()
        );

        return deviceRepository.existsByProgramManagerIdAndPersonId(
            pmId.id(),
            pId.id()
        );
    }
}
