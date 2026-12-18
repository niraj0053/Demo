package com.integra.customermgmt.ports.adapter.services;

import com.integra.customermgmt.application.KYC.CustomField.ProgramManager.ProgramManagerCustomFieldApplicationServices;
import com.integra.customermgmt.application.KYC.CustomField.ProgramManager.command.CreateProgramManagerCustomFieldCommand;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * PoolAccountServices
 */
@RestController
@RequestMapping(value = "customermgmt/customField")
@Tag(
    name = "Custom field services",
    description = "API to create and manage custom fields"
)
public class ProgramManagerCustomFieldWebServices {

    private ProgramManagerCustomFieldApplicationServices programManagerCustomFieldApplicationServices;

    public ProgramManagerCustomFieldWebServices(
        ProgramManagerCustomFieldApplicationServices programManagerCustomFieldApplicationServices
    ) {
        this.programManagerCustomFieldApplicationServices =
            programManagerCustomFieldApplicationServices;
    }

    @Operation(summary = "Create a custom field", description = "")
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "201",
                description = "The custom field created successfully",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Bad incoming request from the client. Check fields in the incoming message.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "404",
                description = "The resource not found",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "409",
                description = "The custom field already exists",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "500",
                description = "Internal server error. Unable to process request",
                content = @Content
            ),
        }
    )
    @RequestMapping(value = "/programManager/", method = RequestMethod.POST)
    @ResponseStatus(code = HttpStatus.CREATED)
    public ResponseEntity<Void> createCustomField(
        @RequestBody CreateProgramManagerCustomFieldCommand aCommand
    ) {
        programManagerCustomFieldApplicationServices.create(aCommand);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
