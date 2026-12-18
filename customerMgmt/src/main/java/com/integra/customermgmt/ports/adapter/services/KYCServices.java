package com.integra.customermgmt.ports.adapter.services;

import com.integra.customermgmt.application.KYC.KYCApplicationServices;
import com.integra.customermgmt.application.KYC.commands.MinimalKycCommand;
import com.integra.customermgmt.application.KYC.commands.PerformFullKycCommand;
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
 * KYCServices
 */
@RestController
@RequestMapping("customermgmt/kyc")
@Tag(
    name = "Kyc Services",
    description = "The kyc service provides api to perform minimal/full kyc "
)
public class KYCServices {

    private KYCApplicationServices aKycApplicationServices;

    public KYCServices(KYCApplicationServices aKycApplicationServices) {
        this.aKycApplicationServices = aKycApplicationServices;
    }

    @Operation(
        summary = "Perform minimal kyc",
        description = "The API to perform minimal kyc of a person."
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "The kyc is performed.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Bad incoming request from the client. Check fields in the incoming message.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "401",
                description = "The person is not registered.",
                content = @Content
            ),
        }
    )
    @RequestMapping(value = "/performMinimalKyc", method = RequestMethod.PUT)
    @ResponseStatus(code = HttpStatus.OK)
    public ResponseEntity<Void> performMinimalKyc(
        @RequestBody MinimalKycCommand aCommand
    ) {
        aKycApplicationServices.performMinimalKYC(aCommand);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @Operation(
        summary = "Perform full kyc",
        description = "The API to perform minimal kyc of a person."
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "The kyc is performed.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Bad incoming request from the client. Check fields in the incoming message.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "401",
                description = "The person is not registered.",
                content = @Content
            ),
        }
    )
    @RequestMapping(value = "/performFullKyc", method = RequestMethod.PUT)
    @ResponseStatus(code = HttpStatus.OK)
    public ResponseEntity<Void> performFullKyc(
        @RequestBody PerformFullKycCommand aCommand
    ) {
        aKycApplicationServices.performFullKYC(aCommand);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
