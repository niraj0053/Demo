package com.integra.customermgmt.ports.adapter.resources;

import com.integra.customermgmt.application.KYC.Person.Device.service.DeviceApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * PersonDeviceResource
 */
@RestController
@RequestMapping(value = "customermgmt/person/device", method = RequestMethod.GET)
@Tag(
    name = "Person Device Resource",
    description = "API to provide access to the person device domain model. Meant only for the consumption in between microservices."
)
public class PersonDeviceResource {

    private DeviceApplicationService deviceApplicationService;

    public PersonDeviceResource(DeviceApplicationService deviceApplicationService) {
        this.deviceApplicationService = deviceApplicationService;
    }

    @Operation(
        summary = "Get Device Details by Person ID and Program Manager ID",
        description = "The API to fetch device details based on person ID and program manager ID"
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "The device details retrieved successfully",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Bad incoming request from the client. Check fields in the incoming message.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "404",
                description = "Resource does not exist (eg: person not found, device not found, program manager does not exist)",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "403",
                description = "Resource not in active state (eg: program manager not active, person not active)",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "500",
                description = "Internal server error. Unable to process request",
                content = @Content
            ),
        }
    )
    @RequestMapping(value = "/{personId}/{programManagerId}/details")
    @ResponseStatus(code = HttpStatus.OK)
    public Map<String, Object> getDeviceDetails(
        @PathVariable @Schema(example = "919824561458") String personId,
        @PathVariable @Schema(example = "ibkart") String programManagerId
    ) {
        return deviceApplicationService.getDeviceDetailsAsMap(personId, programManagerId);
    }

    @Operation(
        summary = "Check if Device Exists by Person ID and Program Manager ID",
        description = "The API to check if a device exists for a given person ID and program manager ID"
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "Device existence status retrieved successfully",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Bad incoming request from the client. Check fields in the incoming message.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "404",
                description = "Resource does not exist (eg: person not found, program manager does not exist)",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "403",
                description = "Resource not in active state (eg: program manager not active, person not active)",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "500",
                description = "Internal server error. Unable to process request",
                content = @Content
            ),
        }
    )
    @RequestMapping(value = "/{personId}/{programManagerId}/exists")
    @ResponseStatus(code = HttpStatus.OK)
    public Boolean deviceExists(
        @PathVariable @Schema(example = "919824561458") String personId,
        @PathVariable @Schema(example = "ibkart") String programManagerId
    ) {
        return deviceApplicationService.deviceExists(personId, programManagerId);
    }
}
