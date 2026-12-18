package com.integra.programMngrMgmt.ports.adapter.services;

import com.integra.programMngrMgmt.application.ProgramManagerApplicationServices;
import com.integra.programMngrMgmt.application.command.ActivateProgramMngrCommand;
import com.integra.programMngrMgmt.application.command.AddProgramManagerCommand;
import com.integra.programMngrMgmt.application.command.DeactivateProgramMngrCommand;
import com.integra.programMngrMgmt.application.command.SuspendProgramMngrcommand;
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
 * ProgramManagerServices
 */
@RestController
@RequestMapping("/programManager")
@Tag(
    name = "Program Manager Management Services",
    description = "The program manager management service " +
    "provides api to add and manage program manager lifecycle"
)
public class ProgramManagerServices {

    private ProgramManagerApplicationServices applicationServices;

    public ProgramManagerServices(
        ProgramManagerApplicationServices applicationServices
    ) {
        this.applicationServices = applicationServices;
    }

    @Operation(
        summary = "Add a program manager.",
        description = "The API adds a program manager and will be activated by default."
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "201",
                description = "The program manager added successfully.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Bad incoming request from the client. Check fields in the incoming message.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "409",
                description = "The program manager already registered.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "500",
                description = "Internal server error. unable to process the request.",
                content = @Content
            ),
        }
    )
    @RequestMapping(value = "/", method = RequestMethod.POST)
    @ResponseStatus(code = HttpStatus.CREATED)
    public ResponseEntity<Void> addProgramManager(
        @RequestBody AddProgramManagerCommand aCommand
    ) {
        applicationServices.addProgramManager(aCommand);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(
        summary = "Activate a program manager.",
        description = "The API will activate a program manager."
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "The program manager activated successfully.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Bad incoming request from the client. Check fields in the incoming message.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "404",
                description = "The program manager not found.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "500",
                description = "Internal server error. unable to process the request.",
                content = @Content
            ),
        }
    )
    @RequestMapping(value = "status/activate", method = RequestMethod.PUT)
    @ResponseStatus(code = HttpStatus.OK)
    public ResponseEntity<Void> activateProgramManager(
        @RequestBody ActivateProgramMngrCommand aCommand
    ) {
        applicationServices.activateProgramManager(aCommand);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @Operation(
        summary = "Deactivate a program manager.",
        description = "The API will deactivate a program manager."
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "The program manager deactivated successfully.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Bad incoming request from the client. Check fields in the incoming message.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "404",
                description = "The program manager not found.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "500",
                description = "Internal server error. unable to process the request.",
                content = @Content
            ),
        }
    )
    @RequestMapping(value = "status/deactivate", method = RequestMethod.PUT)
    @ResponseStatus(code = HttpStatus.OK)
    public ResponseEntity<Void> deactivateProgramManager(
        @RequestBody DeactivateProgramMngrCommand aCommand
    ) {
        applicationServices.deactivateProgramManager(aCommand);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @Operation(
        summary = "Suspend a program manager.",
        description = "The API will suspend a program manager."
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "The program manager suspended successfully.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Bad incoming request from the client. Check fields in the incoming message.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "404",
                description = "The program manager not found.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "500",
                description = "Internal server error. unable to process the request.",
                content = @Content
            ),
        }
    )
    @RequestMapping(value = "status/suspend", method = RequestMethod.PUT)
    @ResponseStatus(code = HttpStatus.OK)
    public ResponseEntity<Void> suspendProgramManager(
        @RequestBody SuspendProgramMngrcommand aCommand
    ) {
        applicationServices.suspendProgramManager(aCommand);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
