package com.integra.customermgmt.ports.adapter.resources;

import com.integra.customermgmt.application.KYC.CustomField.CustomFieldApplicationServices;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "customermgmt/customField/", method = RequestMethod.GET)
public class CustomFieldResource {

    private CustomFieldApplicationServices applicationService;

    public CustomFieldResource(
        CustomFieldApplicationServices applicationService
    ) {
        super();
        this.applicationService = applicationService;
    }

    @Operation(
        summary = "Check whether custom field exists",
        description = "The API to check wether custom field exists or not"
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "The custom field retrieved successfully",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Bad incoming request from the client. Check fields in the incoming message.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "404",
                description = "Resource do not exists.(eg: wallet not found, program manager do not exists)",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "403",
                description = "Resource not in active state.(eg: program manager not active,  wallet not in active state and so on.)",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "500",
                description = "Internal server error. Unable to process request",
                content = @Content
            ),
        }
    )
    @RequestMapping(value = "/{customFieldId}/isExists")
    @ResponseStatus(code = HttpStatus.OK)
    public Boolean isExists(
        @PathVariable @Schema(example = "aadhar") String customFieldId
    ) {
        return applicationService.isExists(customFieldId);
    }
}
