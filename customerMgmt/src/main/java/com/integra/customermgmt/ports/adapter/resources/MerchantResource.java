package com.integra.customermgmt.ports.adapter.resources;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.integra.customermgmt.application.KYC.Merchant.MerchantApplicationServices;
import com.integra.customermgmt.application.KYC.Merchant.query.MerchantMobileNumberDTO;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * MerchantResource
 */
@RestController
@RequestMapping(value = "/customermgmt/merchant", method = RequestMethod.GET)
@Tag(name = "Merchant Resource", description = "API to provide access to the merchant domain model. Meant only for the consumption in between microservices.")
public class MerchantResource {

	private MerchantApplicationServices merchantApplicationServices;

	public MerchantResource(MerchantApplicationServices merchantApplicationServices) {
		this.merchantApplicationServices = merchantApplicationServices;
	}

	@RequestMapping(value = "/mobileNumber")
	public MerchantMobileNumberDTO getMobilebNumber(@RequestParam String merchantId) {
		MerchantMobileNumberDTO mobileNumber = merchantApplicationServices.getMerchantMobileNumber(merchantId);
		return mobileNumber;
	}

	@Operation(summary = "Check whether merchant is active", description = "The API to check whether merchant is active or not")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "The merchant status retrieved successfully", content = @Content),
			@ApiResponse(responseCode = "400", description = "Bad incoming request from the client. Check fields in the incoming message.", content = @Content),
			@ApiResponse(responseCode = "404", description = "Resource do not exists.(eg: merchant not found, program manager do not exists)", content = @Content),
			@ApiResponse(responseCode = "403", description = "Resource not in active state.(eg: program manager not active.)", content = @Content),
			@ApiResponse(responseCode = "500", description = "Internal server error. Unable to process request", content = @Content), })
	@RequestMapping(value = "/{cifNumber}/isActive")
	@ResponseStatus(code = HttpStatus.OK)
	public Boolean isPersonActive(@PathVariable @Schema(example = "919824561777") String walletId,
			@PathVariable @Schema(example = "ibkart") String programMngrId) {

		Boolean isActive = true;
		return isActive;
	}

}
