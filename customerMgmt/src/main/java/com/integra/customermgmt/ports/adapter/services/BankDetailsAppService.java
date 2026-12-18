package com.integra.customermgmt.ports.adapter.services;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.integra.customermgmt.application.KYC.BankDetails.BankDetailsApplicationService;
import com.integra.customermgmt.application.KYC.BankDetails.command.AddBankDetailsCommand;
import com.integra.customermgmt.application.KYC.BankDetails.command.ChangePrimaryAccountNumberCommand;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping(value = "customermgmt/bankDetails")
@Tag(name = "Bank Details")
public class BankDetailsAppService {

    private final BankDetailsApplicationService bankDetailsApplicationService;

    public BankDetailsAppService(BankDetailsApplicationService bankDetailsApplicationService) {
        this.bankDetailsApplicationService = bankDetailsApplicationService;
    }

    @Operation(summary = "Add Bank Details", description = "Adds new bank details")
    @ApiResponse(responseCode = "201", description = "Bank details added successfully")
    @ApiResponse(responseCode = "400", description = "Bad Request - Invalid input data")
    @ApiResponse(responseCode = "500", description = "Internal Server Error - An unexpected error occurred")
    @ApiResponse(responseCode = "401", description = "Unauthorized - Authentication is required")
    @ApiResponse(responseCode = "403", description = "Forbidden - You do not have permission to access this resource")
    @ApiResponse(responseCode = "404", description = "Not Found - The specified resource could not be found")

    @RequestMapping(value = "/", method = RequestMethod.POST)
    @ResponseStatus(code = HttpStatus.CREATED)
    public ResponseEntity<Void> createBankDetails(@RequestBody AddBankDetailsCommand command) {
        bankDetailsApplicationService.add(command);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "Change Primary Account Number", description = "Changes the primary account number for bank details")
    @ApiResponse(responseCode = "200", description = "Primary account number changed successfully")
    @ApiResponse(responseCode = "400", description = "Bad Request - Invalid input data")
    @ApiResponse(responseCode = "500", description = "Internal Server Error - An unexpected error occurred")
    @ApiResponse(responseCode = "401", description = "Unauthorized - Authentication is required")
    @ApiResponse(responseCode = "403", description = "Forbidden - You do not have permission to access this resource")
    @ApiResponse(responseCode = "404", description = "Not Found - The specified resource could not be found")

    @RequestMapping(value = "/primaryAccount", method = RequestMethod.PUT)
    @ResponseStatus(code = HttpStatus.OK)
    public ResponseEntity<Void> changePrimaryAccountNumber(@RequestBody ChangePrimaryAccountNumberCommand command) {
        bankDetailsApplicationService.changePrimaryAccountNumber(command);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

}
