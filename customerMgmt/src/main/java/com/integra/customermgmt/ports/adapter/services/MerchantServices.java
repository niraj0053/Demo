package com.integra.customermgmt.ports.adapter.services;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.integra.customermgmt.application.KYC.Merchant.MerchantApplicationServices;
import com.integra.customermgmt.application.KYC.Merchant.command.ChangeMerchantEmailAddressCommand;
import com.integra.customermgmt.application.KYC.Merchant.command.ChangeMerchantNameCommand;
import com.integra.customermgmt.application.KYC.Merchant.command.ChangeMerchantPostalAddressCommand;
import com.integra.customermgmt.application.KYC.Merchant.command.ChangeMerchantSettlementAccountCommand;
import com.integra.customermgmt.application.KYC.Merchant.command.RegisterMerchantCommand;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * MerchantServies
 */
@RestController
@RequestMapping(value = "customermgmt/merchant")
@Tag(name = "Merchant Services", description = "The merchant service provides api to add, "
		+ "manage merchant lifecycle, manipulate merchant information and retrieve merchant specific details")
public class MerchantServices {

	private MerchantApplicationServices merchantApplicationServices;

	public MerchantServices(MerchantApplicationServices merchantApplicationServices) {
		this.merchantApplicationServices = merchantApplicationServices;
	}

	@Operation(summary = "Add a merchant.", description = "The API to add a merchant. Once merchant is added successfully, "
			+ "it will open a merchant wallet")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "201", description = "The merchant added successfully.", content = @Content),
			@ApiResponse(responseCode = "400", description = "Bad incoming request from the client. Check fields in the incoming message.", content = @Content),
			@ApiResponse(responseCode = "403", description = "Resource not in active state.(eg: program manager not active)", content = @Content),
			@ApiResponse(responseCode = "409", description = "The merchant already added.", content = @Content), })
	@RequestMapping(value = "/", method = RequestMethod.POST)
	@ResponseStatus(code = HttpStatus.CREATED)
	public void addMerchant(@RequestBody RegisterMerchantCommand aCommand) {
		merchantApplicationServices.registerMerchant(aCommand);
	}

	@Operation(summary = "Change merchant address.")
	@ApiResponses(value = { @ApiResponse(responseCode = "200", description = "Merchant address changed successfully."),
			@ApiResponse(responseCode = "400", description = "Bad incoming request from the client. Check incoming message fields.", content = @Content),
			@ApiResponse(responseCode = "404", description = "Details not found for specified merchant. Maybe the merchant is not added.", content = @Content) })
	@RequestMapping(value = "/address", method = RequestMethod.PUT)
	@ResponseStatus(code = HttpStatus.OK)
	public void changeMerchantAddress(@RequestBody ChangeMerchantPostalAddressCommand aCommand) {
		merchantApplicationServices.changePostalAddress(aCommand);
	}

	@Operation(summary = "Change merchant email address.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Merchant email address changed successfully."),
			@ApiResponse(responseCode = "400", description = "Bad incoming request from the client. Check incoming message fields.", content = @Content),
			@ApiResponse(responseCode = "404", description = "Details not found for specified merchant. Maybe the merchant is not registered.", content = @Content) })

	@RequestMapping(value = "/emailAddress", method = RequestMethod.PUT)
	@ResponseStatus(code = HttpStatus.OK)
	public void changeMerchantEmailAddress(@RequestBody ChangeMerchantEmailAddressCommand aCommand) {
		merchantApplicationServices.changeEmailAddress(aCommand);
	}

	@Operation(summary = "Change merchant full name")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Merchant full name changed successfully."),
			@ApiResponse(responseCode = "400", description = "Bad incoming request from the client. Check incoming message fields.", content = @Content),
			@ApiResponse(responseCode = "404", description = "Details not found for specified merchant. Maybe the merchant is not registered.", content = @Content) })

	@RequestMapping(value = "/fullName", method = RequestMethod.PUT)
	@ResponseStatus(code = HttpStatus.OK)
	public void changeMerchantFullName(@RequestBody ChangeMerchantNameCommand aCommand) {
		merchantApplicationServices.changeFullName(aCommand);
	}

	@Operation(summary = "Change merchant settlement account number")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Person setllement account number changed successfully."),
			@ApiResponse(responseCode = "400", description = "Bad incoming request from the client. Check incoming message fields.", content = @Content),
			@ApiResponse(responseCode = "404", description = "Details not found for specified merchant. Maybe the merchant is not registered.", content = @Content) })

	@RequestMapping(value = "/settlementAccount", method = RequestMethod.PUT)
	@ResponseStatus(code = HttpStatus.OK)
	public void changeMerchantSettlementAccount(@RequestBody ChangeMerchantSettlementAccountCommand aCommand) {
		merchantApplicationServices.changeSettlementAccount(aCommand);
	}

}
