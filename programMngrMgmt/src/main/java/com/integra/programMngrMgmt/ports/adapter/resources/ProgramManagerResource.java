package com.integra.programMngrMgmt.ports.adapter.resources;

import com.integra.programMngrMgmt.application.ProgramManagerApplicationServices;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * ProgramManagerResource
 */
@RestController
@RequestMapping(value = "/programManager", method = RequestMethod.GET)
@Tag(name = "Program Manager Resource", description = "API to get access to program manager resource. Meant for consumption in between microservices.")
public class ProgramManagerResource {

    private ProgramManagerApplicationServices applicationServices;

    public ProgramManagerResource(
            ProgramManagerApplicationServices applicationServices) {
        this.applicationServices = applicationServices;
    }

    @Operation(summary = "check program manager is active", description = "")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "The status retrieved successfully.", content = @Content),
            @ApiResponse(responseCode = "400", description = "Bad incoming request from the client. Check fields in the incoming message.", content = @Content),
            @ApiResponse(responseCode = "404", description = "The program manager not found.", content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error. unable to process the request.", content = @Content),
    })
    @RequestMapping(value = "/{id}/isActive")
    @ResponseStatus(code = HttpStatus.OK)
    public Boolean isProgramManagerActive(
            @PathVariable @Schema(example = "ibkart") String id) {
        return applicationServices.isProgramManagerActive(id);
    }
    
    @Operation(summary = "check program manager exists", description = "")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "The status retrieved successfully.", content = @Content),
            @ApiResponse(responseCode = "400", description = "Bad incoming request from the client. Check fields in the incoming message.", content = @Content),
            @ApiResponse(responseCode = "404", description = "The program manager not found.", content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error. unable to process the request.", content = @Content),
    })
    @RequestMapping(value = "/{id}/exists")
    @ResponseStatus(code = HttpStatus.OK)
    public Boolean isProgramManagerExists(
            @PathVariable @Schema(example = "ibkart") String id) {

        return applicationServices.isProgramManagerExists(id);
    }
}