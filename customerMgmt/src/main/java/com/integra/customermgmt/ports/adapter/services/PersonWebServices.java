package com.integra.customermgmt.ports.adapter.services;

import com.integra.customermgmt.application.KYC.Person.PersonApplicationServices;
import com.integra.customermgmt.application.KYC.Person.commands.ActivatePersonCommand;
import com.integra.customermgmt.application.KYC.Person.commands.BlockPersonCommand;
import com.integra.customermgmt.application.KYC.Person.commands.ChangeCustomFeildCommand;
import com.integra.customermgmt.application.KYC.Person.commands.ChangePersonCustomFieldsCommand;
import com.integra.customermgmt.application.KYC.Person.commands.ChangePersonEmailAddressCommand;
import com.integra.customermgmt.application.KYC.Person.commands.ChangePersonFullNameCommand;
import com.integra.customermgmt.application.KYC.Person.commands.ChangePersonGroupCommand;
import com.integra.customermgmt.application.KYC.Person.commands.ChangePersonMobileNumberCommand;
import com.integra.customermgmt.application.KYC.Person.commands.ChangePersonContactInfoCommand;
import com.integra.customermgmt.application.KYC.Person.commands.ChangePersonPostalAddressCommand;
import com.integra.customermgmt.application.KYC.Person.commands.ChangePersonSettlementAccountCommand;
import com.integra.customermgmt.application.KYC.Person.commands.PersonProfileUpdateCommand;
import com.integra.customermgmt.application.KYC.Person.commands.RegisterPersonCommand;
import com.integra.customermgmt.application.KYC.Person.commands.SuspendPersonCommand;
import com.integra.customermgmt.application.KYC.Person.query.PersonDetailsDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * PersonServices
 */
@RestController
@RequestMapping(value = "customermgmt/person")
@Tag(
    name = "Person Services",
    description = "The person service provides api to register, " +
    "manage person lifecycle, manipulate person information and retrieve person specific details"
)
public class PersonWebServices {

    private PersonApplicationServices aPersonApplicationServices;

    public PersonWebServices(PersonApplicationServices applicationServices) {
        this.aPersonApplicationServices = applicationServices;
    }

    @Operation(
        summary = "Register a person.",
        description = "The API registers a person, create an empty Kyc document on successfull registration."
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "201",
                description = "The person registered successfully.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Bad incoming request from the client. Check fields in the incoming message.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "403",
                description = "Resource not in active state.(eg: program manager not active)",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "409",
                description = "The person already registered.",
                content = @Content
            ),
        }
    )
    @RequestMapping(value = "/", method = RequestMethod.POST)
    @ResponseStatus(code = HttpStatus.CREATED)
    public ResponseEntity<Void> registerPerson(
        @RequestBody RegisterPersonCommand aCommand
    ) {
        aPersonApplicationServices.registerPerson(aCommand);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "Get person details.")
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "Person details retrieved successfully.",
                content = {
                    @Content(
                        mediaType = "application/json",
                        schema = @Schema(
                            implementation = PersonDetailsDTO.class
                        )
                    ),
                }
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Bad incoming request from the client. Check incoming message fields.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "404",
                description = "Details not found for specified person. Maybe the person is not registered.",
                content = @Content
            ),
        }
    )
    @RequestMapping(value = "/", method = RequestMethod.GET)
    public ResponseEntity<PersonDetailsDTO> getPersonDetails(
        @RequestParam(required = false) String mobileNumber,
        @RequestParam(required = false) String personId,
        @RequestParam(required = false) String programManagerId
    ) {
        PersonDetailsDTO personDetailsDTO =
            aPersonApplicationServices.getPersonDetails(
                mobileNumber,
                personId,
                programManagerId
            );
        return new ResponseEntity<>(personDetailsDTO, HttpStatus.OK);
    }

    @Operation(summary = "Change Person address.")
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "Person address changed successfully."
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Bad incoming request from the client. Check incoming message fields.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "401",
                description = "Details not found for specified person. Maybe the person is not registered.",
                content = @Content
            ),
        }
    )
    @RequestMapping(value = "/address", method = RequestMethod.PUT)
    @ResponseStatus(code = HttpStatus.OK)
    public ResponseEntity<Void> changePersonAddress(
        @RequestBody ChangePersonPostalAddressCommand aCommand
    ) {
        aPersonApplicationServices.changePostalAddress(aCommand);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @Operation(summary = "Change Person email address.")
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "Person email address changed successfully."
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Bad incoming request from the client. Check incoming message fields.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "401",
                description = "Details not found for specified person. Maybe the person is not registered.",
                content = @Content
            ),
        }
    )
    @RequestMapping(value = "/emailAddress", method = RequestMethod.PUT)
    @ResponseStatus(code = HttpStatus.OK)
    public ResponseEntity<Void> changePersonEmailAddress(
        @RequestBody ChangePersonEmailAddressCommand aCommand
    ) {
        aPersonApplicationServices.changeEmailAddress(aCommand);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    //new method to change person mobile number
    @Operation(summary = "Change Person mobile number.")
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "Person mobile number changed successfully."
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Bad incoming request from the client. Check incoming message fields.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "401",
                description = "Details not found for specified person. Maybe the person is not registered.",
                content = @Content
            ),
        }
    )
    @RequestMapping(value = "/mobileNumber", method = RequestMethod.PUT)
    @ResponseStatus(code = HttpStatus.OK)
    public ResponseEntity<Void> changePersonMobileNumber(
        @RequestBody ChangePersonMobileNumberCommand aCommand
    ) {
        aPersonApplicationServices.changeMobileNumber(aCommand);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @Operation(summary = "Change Person full name")
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "Person full name changed successfully."
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Bad incoming request from the client. Check incoming message fields.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "401",
                description = "Details not found for specified person. Maybe the person is not registered.",
                content = @Content
            ),
        }
    )
    @RequestMapping(value = "/fullName", method = RequestMethod.PUT)
    @ResponseStatus(code = HttpStatus.OK)
    public ResponseEntity<Void> changePersonFullName(
        @RequestBody ChangePersonFullNameCommand aCommand
    ) {
        aPersonApplicationServices.changeFullName(aCommand);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @Operation(summary = "Change Person settlement account number")
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "Person setllement account number changed successfully."
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Bad incoming request from the client. Check incoming message fields.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "401",
                description = "Details not found for specified person. Maybe the person is not registered.",
                content = @Content
            ),
        }
    )
    @RequestMapping(value = "/settlementAccount", method = RequestMethod.PUT)
    @ResponseStatus(code = HttpStatus.OK)
    public ResponseEntity<Void> changePersonSettlementAccount(
        @RequestBody ChangePersonSettlementAccountCommand aCommand
    ) {
        aPersonApplicationServices.changeSettlementAccount(aCommand);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    // api to activate person

    @Operation(summary = "Activate Person")
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "Person activated successfully."
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Bad incoming request from the client. Check incoming message fields.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "401",
                description = "Details not found for specified person. Maybe the person is not registered.",
                content = @Content
            ),
        }
    )
    @RequestMapping(value = "/activate", method = RequestMethod.PUT)
    @ResponseStatus(code = HttpStatus.OK)
    public ResponseEntity<Void> activatePerson(
        @RequestBody ActivatePersonCommand aCommand
    ) {
        aPersonApplicationServices.activatePerson(aCommand);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    //api to  block person
    @Operation(summary = "Block Person")
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "Person blocked successfully."
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Bad incoming request from the client. Check incoming message fields.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "401",
                description = "Details not found for specified person. Maybe the person is not registered.",
                content = @Content
            ),
        }
    )
    @RequestMapping(value = "/block", method = RequestMethod.PUT)
    @ResponseStatus(code = HttpStatus.OK)
    public ResponseEntity<Void> blockPerson(
        @RequestBody BlockPersonCommand aCommand
    ) {
        aPersonApplicationServices.blockPerson(aCommand);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    //api to suspend person
    @Operation(summary = "Suspend Person")
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "Person suspended successfully."
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Bad incoming request from the client. Check incoming message fields.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "401",
                description = "Details not found for specified person. Maybe the person is not registered.",
                content = @Content
            ),
        }
    )
    @RequestMapping(value = "/suspend", method = RequestMethod.PUT)
    @ResponseStatus(code = HttpStatus.OK)
    public ResponseEntity<Void> suspendPerson(
        @RequestBody SuspendPersonCommand aCommand
    ) {
        aPersonApplicationServices.suspendPerson(aCommand);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @Operation(summary = "Change custom field value")
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "Custom field value changed successfully."
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Bad incoming request from the client. Check incoming message fields.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "401",
                description = "Details not found for specified person. Maybe the person is not registered.",
                content = @Content
            ),
        }
    )
    @RequestMapping(value = "/customField/value", method = RequestMethod.PUT)
    @ResponseStatus(code = HttpStatus.OK)
    public ResponseEntity<Void> changeCustomFieldValue(
        @RequestBody ChangeCustomFeildCommand aCommand
    ) {
        aPersonApplicationServices.updateCustomField(aCommand);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @Operation(summary = "Update multiple custom fields for a person")
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "Person custom fields updated successfully."
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Bad incoming request from the client. Check incoming message fields.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "401",
                description = "Details not found for specified person. Maybe the person is not registered.",
                content = @Content
            ),
        }
    )
    @RequestMapping(value = "/customFields", method = RequestMethod.PUT)
    @ResponseStatus(code = HttpStatus.OK)
    public ResponseEntity<Void> updateCustomFields(
        @RequestBody ChangePersonCustomFieldsCommand aCommand
    ) {
        aPersonApplicationServices.updateCustomFields(aCommand);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @Operation(summary = "Change Person group")
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "Person group changed successfully."
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Bad incoming request from the client. Check incoming message fields.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "401",
                description = "Details not found for specified person. Maybe the person is not registered.",
                content = @Content
            ),
        }
    )
    @RequestMapping(value = "/group", method = RequestMethod.PUT)
    @ResponseStatus(code = HttpStatus.OK)
    public ResponseEntity<Void> changePersonGroup(
        @RequestBody ChangePersonGroupCommand aCommand
    ) {
        aPersonApplicationServices.changePersonGroup(aCommand);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @Operation(summary = "Update contact info of a person")
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "Person multiple fields updated successfully."
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Bad incoming request from the client. Check incoming message fields.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "401",
                description = "Details not found for specified person. Maybe the person is not registered.",
                content = @Content
            ),
        }
    )
    @RequestMapping(value = "/contactInformation", method = RequestMethod.PUT)
    @ResponseStatus(code = HttpStatus.OK)
    public ResponseEntity<Void> updateMultipleFields(
        @RequestBody ChangePersonContactInfoCommand aCommand
    ) {
        aPersonApplicationServices.updateContactInfo(aCommand);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @Operation(summary = "Update person profile information")
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "Person profile information updated successfully."
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Bad incoming request from the client. Check incoming message fields.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "401",
                description = "Details not found for specified person. Maybe the person is not registered.",
                content = @Content
            ),
        }
    )
    @RequestMapping(value = "/profile", method = RequestMethod.PUT)
    @ResponseStatus(code = HttpStatus.OK)
    public ResponseEntity<Void> updatePersonProfile(
        @RequestBody PersonProfileUpdateCommand aCommand
    ) {
        aPersonApplicationServices.updatePersonProfile(aCommand);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
