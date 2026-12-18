package com.integra.customermgmt.ports.adapter.services;

import com.integra.customermgmt.application.DomainConfiguration.DomainConfigurationApplicationService;
import com.integra.customermgmt.application.DomainConfiguration.commands.AddDomainConfigurationCommand;
import com.integra.customermgmt.application.DomainConfiguration.commands.ChangeKycDomainConfigurationCommand;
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
@RequestMapping(value = "customermgmt/domainConfiguration")
@Tag(
    name = "Domain Configuration Services",
    description = "The domain configuration services provide API to add domain configuration of the system."
)
public class DomainConfigurationServices {

    private DomainConfigurationApplicationService applicationService;

    protected DomainConfigurationServices(
        DomainConfigurationApplicationService applicationService
    ) {
        super();
        this.applicationService = applicationService;
    }

    @Operation(
        summary = "Add a Domain Configuration",
        description = "The API to add a domain configuration."
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "201",
                description = "The domain configuration added successfully",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Bad incoming request from the client. Check fields in the incoming message.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "404",
                description = "Resource not exists.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "409",
                description = "Domain configuration already exists.",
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
    public ResponseEntity<Void> addDomainConfiguration(
        @RequestBody AddDomainConfigurationCommand command
    ) {
        applicationService.addDomainConfiguration(command);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(
        summary = "Change kyc Domain Configuration",
        description = "The API to change the kyc domain configuration."
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "The domain configuration changed successfully",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Bad incoming request from the client. Check fields in the incoming message.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "404",
                description = "Resource not exists.",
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
    public ResponseEntity<Void> changeKycDomainConfiguration(
        @RequestBody ChangeKycDomainConfigurationCommand command
    ) {
        applicationService.changeKycDomainConfiguration(command);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
