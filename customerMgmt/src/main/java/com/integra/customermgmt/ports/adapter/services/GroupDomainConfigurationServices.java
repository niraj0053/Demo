package com.integra.customermgmt.ports.adapter.services;

import com.integra.customermgmt.application.DomainConfiguration.GroupDomainConfiguration.GroupDomainConfigurationApplicationService;
import com.integra.customermgmt.application.DomainConfiguration.GroupDomainConfiguration.commands.ChangeGroupKycDomainConfigurationCommand;
import com.integra.customermgmt.application.DomainConfiguration.GroupDomainConfiguration.commands.PersonBrokerIdDisableCommand;
import com.integra.customermgmt.application.DomainConfiguration.GroupDomainConfiguration.commands.PersonBrokerIdEnableCommand;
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
@RequestMapping("customermgmt/domainConfiguration/group")
@Tag(
    name = "Group Domain Configuration Services",
    description = "The group domain configuration services provide API to change group domain configuration."
)
public class GroupDomainConfigurationServices {

    private GroupDomainConfigurationApplicationService applicationService;

    protected GroupDomainConfigurationServices(
        GroupDomainConfigurationApplicationService applicationService
    ) {
        super();
        this.applicationService = applicationService;
    }

    @Operation(
        summary = "Change Group kyc Domain Configuration",
        description = "The API to change the group kyc domain configuration."
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "The group domain configuration changed successfully",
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
    @RequestMapping(value = "/kyc", method = RequestMethod.PUT)
    @ResponseStatus(code = HttpStatus.OK)
    public ResponseEntity<Void> changeGroupKycDomainConfiguration(
        @RequestBody ChangeGroupKycDomainConfigurationCommand command
    ) {
        applicationService.changeGroupKycDomainConfiguration(command);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @Operation(
        summary = "Enable broker ID association for a person",
        description = "Enable the association of a broker ID with a person by updating the relevant group domain configuration.",
        responses = {
            @ApiResponse(
                responseCode = "200",
                description = "The person broker id enabled successfully",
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
    @RequestMapping(value = "/personBrokerIdEnable", method = RequestMethod.PUT)
    @ResponseStatus(code = HttpStatus.OK)
    public ResponseEntity<Void> enablePersonBrokerId(
        @RequestBody PersonBrokerIdEnableCommand command
    ) {
        applicationService.enablePersonBrokerId(command);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @Operation(
        summary = "Disable broker ID association for a person",
        description = "Disable the association of a broker ID with a person by updating the relevant group domain configuration.",
        responses = {
            @ApiResponse(
                responseCode = "200",
                description = "The person broker id disabled successfully",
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
    @RequestMapping(
        value = "/personBrokerIdDisable",
        method = RequestMethod.PUT
    )
    @ResponseStatus(code = HttpStatus.OK)
    public ResponseEntity<Void> disablePersonBrokerId(
        @RequestBody PersonBrokerIdDisableCommand command
    ) {
        applicationService.disablePersonBrokerId(command);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
