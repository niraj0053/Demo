package com.integra.customermgmt.ports.adapter.services;

import com.integra.customermgmt.application.KYC.Person.Device.Command.RegisterDeviceCommand;
import com.integra.customermgmt.application.KYC.Person.Device.Command.UpdateDeviceCommand;
import com.integra.customermgmt.application.KYC.Person.Device.service.DeviceApplicationService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "customermgmt/person/device")
@Tag(
    name = "Device Resource",
    description = "API to manage device registration and updates for persons"
)
public class PersonDeviceWebService {

    private final DeviceApplicationService deviceApplicationService;

    public PersonDeviceWebService(DeviceApplicationService deviceApplicationService) {
        this.deviceApplicationService = deviceApplicationService;
    }

    @Operation(
        summary = "Register a new device",
        description = "Register a new device for a person with device identity, location, OS, hardware, and application details"
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "201",
                description = "Device registered successfully",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Bad incoming request from the client. Check fields in the incoming message.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "404",
                description = "Resource does not exist (e.g., person not found, program manager not found)",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "403",
                description = "Resource not in active state (e.g., program manager not active, person not active)",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "500",
                description = "Internal server error. Unable to process request",
                content = @Content
            ),
        }
    )
    @PostMapping(value = "/")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<Void> registerDevice(@RequestBody RegisterDeviceCommand command) {
        deviceApplicationService.register(command);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(
        summary = "Update an existing device",
        description = "Update device information including location, OS, hardware, application details, and status"
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "Device updated successfully",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Bad incoming request from the client. Check fields in the incoming message.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "404",
                description = "Resource does not exist (e.g., device not found, person not found, program manager not found)",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "403",
                description = "Resource not in active state (e.g., program manager not active)",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "500",
                description = "Internal server error. Unable to process request",
                content = @Content
            ),
        }
    )
    @PutMapping(value = "/")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<Void> updateDevice(@RequestBody UpdateDeviceCommand command) {
        deviceApplicationService.updateDevice(command);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}

