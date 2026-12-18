package com.integra.customermgmt.ports.adapter.services;

import com.integra.customermgmt.application.Exception.ApplicationExceptionService;
import com.integra.customermgmt.application.Exception.command.AddApplicationExceptionCommand;
import com.integra.customermgmt.application.Exception.command.ChangeApplicationExceptionCommand;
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

@RestController
@RequestMapping(value = "customermgmt/applicationException")
@Tag(
    name = "Define exception error code services",
    description = "API to define and manage error code."
)
public class ApplicationExceptionServices {

    ApplicationExceptionService applicationServices;

    public ApplicationExceptionServices(
        ApplicationExceptionService applicationServices
    ) {
        super();
        this.applicationServices = applicationServices;
    }

    @Operation(
        summary = "Add an exception",
        description = "Define error code for the exceptions."
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "201",
                description = "The error code defined successfully",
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
                description = "The error code already defined",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "500",
                description = "Internal server error. Unable to process request",
                content = @Content
            ),
        }
    )
    @RequestMapping(value = "/", method = RequestMethod.POST)
    @ResponseStatus(code = HttpStatus.CREATED)
    public ResponseEntity<Void> defineErrorCode(
        @RequestBody AddApplicationExceptionCommand command
    ) {
        applicationServices.add(command);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(
        summary = "Change an exception",
        description = "Modify error code for the exceptions."
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "The error code defined successfully",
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
                description = "The error code already defined",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "500",
                description = "Internal server error. Unable to process request",
                content = @Content
            ),
        }
    )
    @RequestMapping(value = "/", method = RequestMethod.PUT)
    @ResponseStatus(code = HttpStatus.OK)
    public ResponseEntity<Void> changeErrorCode(
        @RequestBody ChangeApplicationExceptionCommand command
    ) {
        applicationServices.changeException(command);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
