package com.integra.customermgmt.ports.adapter.services;

import com.integra.customermgmt.application.DomainConfiguration.ProgramManagerDomainConfiguration.ProgramMngrDomainConfigurationApplicationService;
import com.integra.customermgmt.application.DomainConfiguration.ProgramManagerDomainConfiguration.commands.ChangeProgramMngrKycDomainConfigCommand;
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
@RequestMapping(value = "customermgmt/programMngrDomainConfiguration")
@Tag(
    name = "Program Manager Domain Configuration Services",
    description = "The program manager domain configuration services provide API to change program manager domain configuration."
)
public class ProgramMngrDomainConfigurationServices {

    private ProgramMngrDomainConfigurationApplicationService applicationService;

    protected ProgramMngrDomainConfigurationServices(
        ProgramMngrDomainConfigurationApplicationService applicationService
    ) {
        super();
        this.applicationService = applicationService;
    }

    @Operation(
        summary = "Change program manager kyc Domain Configuration",
        description = "The API to change the program manager kyc domain configuration."
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "The program manager domain configuration changed successfully",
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
    public ResponseEntity<Void> changeProgramManagerKycDomainConfiguration(
        @RequestBody ChangeProgramMngrKycDomainConfigCommand command
    ) {
        applicationService.changeProgramMngrKycDomainConfiguration(command);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
