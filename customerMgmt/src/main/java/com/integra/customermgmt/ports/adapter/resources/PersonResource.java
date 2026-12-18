package com.integra.customermgmt.ports.adapter.resources;

import com.integra.customermgmt.application.KYC.Person.PersonApplicationServices;
import com.integra.customermgmt.application.KYC.Person.query.PersonMobileNumberDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Person
 */
@RestController
@RequestMapping(value = "customermgmt/person", method = RequestMethod.GET)
@Tag(
    name = "Person Resource",
    description = "API to provide access to the person domain model. Meant only for the consumption in between microservices."
)
public class PersonResource {

    private PersonApplicationServices personApplicationServices;

    public PersonResource(PersonApplicationServices personApplicationServices) {
        this.personApplicationServices = personApplicationServices;
    }

    @RequestMapping(value = "/mobileNumber")
    public PersonMobileNumberDTO getMobilebNumber(
        @RequestParam @Schema(example = "919824561458") String personId,
        @RequestParam @Schema(example = "ibkart") String programManagerId
    ) {
        PersonMobileNumberDTO mobileNumberDTO =
            personApplicationServices.getPersonMobileNumber(
                personId,
                programManagerId
            );
        return mobileNumberDTO;
    }

    @Operation(
        summary = "Check whether person is active",
        description = "The API to check whether person is active or not"
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "The person status retrieved successfully",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Bad incoming request from the client. Check fields in the incoming message.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "404",
                description = "Resource do not exists.(eg: person not found, program manager do not exists)",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "403",
                description = "Resource not in active state.(eg: program manager not active.)",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "500",
                description = "Internal server error. Unable to process request",
                content = @Content
            ),
        }
    )
    @RequestMapping(value = "/{cifNumber}/isActive")
    @ResponseStatus(code = HttpStatus.OK)
    public Boolean isPersonActive(
        @PathVariable @Schema(example = "919824561458") String walletId,
        @PathVariable @Schema(example = "ibkart") String programMngrId
    ) {
        Boolean isActive = true;
        return isActive;
    }

    //create method to check person is active which accepts personId and programManagerId as input
    @Operation(
        summary = "Check whether person is active",
        description = "The API to check whether person is active or not"
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "The person status retrieved successfully",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Bad incoming request from the client. Check fields in the incoming message.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "404",
                description = "Resource do not exists.(eg: person not found, program manager do not exists)",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "403",
                description = "Resource not in active state.(eg: program manager not active.)",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "500",
                description = "Internal server error. Unable to process request",
                content = @Content
            ),
        }
    )
    @RequestMapping(value = "/{personId}/{programManagerId}/isActive")
    @ResponseStatus(code = HttpStatus.OK)
    public Boolean isActive(
        @PathVariable @Schema(example = "8869957") String personId,
        @PathVariable @Schema(example = "integra") String programManagerId
    ) {
        return personApplicationServices.isActive(personId, programManagerId);
    }

    @Operation(
        summary = "Get person CIF Number",
        description = "The API to get cif number"
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "The person cif number retrieved successfully",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Bad incoming request from the client. Check fields in the incoming message.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "404",
                description = "Resource do not exists.(eg: person not found, program manager do not exists)",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "403",
                description = "Resource not in active state.(eg: program manager not active.)",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "500",
                description = "Internal server error. Unable to process request",
                content = @Content
            ),
        }
    )
    @RequestMapping(value = "/{personId}/{programManagerId}")
    @ResponseStatus(code = HttpStatus.OK)
    public String getCifNumber(
        @PathVariable @Schema(example = "919824561458") String personId,
        @PathVariable @Schema(example = "integra") String programManagerId
    ) {
        return personApplicationServices.getCifNumber(
            personId,
            programManagerId
        );
    }

    @Operation(
        summary = "Get person List of Custom Fields",
        description = "The API to get list of custom fields of a person"
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "The person custom fields retrieved successfully",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Bad incoming request from the client. Check fields in the incoming message.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "404",
                description = "Resource do not exists.(eg: person not found, program manager do not exists)",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "403",
                description = "Resource not in active state.(eg: program manager not active.)",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "500",
                description = "Internal server error. Unable to process request",
                content = @Content
            ),
        }
    )
    @RequestMapping(value = "/{personId}/{programManagerId}/customFields")
    @ResponseStatus(code = HttpStatus.OK)
    public Map<String, Object> getCustomFields(
        @PathVariable @Schema(example = "919824561458") String personId,
        @PathVariable @Schema(example = "integra") String programManagerId
    ) {
        return personApplicationServices.getCustomFields(
            personId,
            programManagerId
        );
    }

    @Operation(
        summary = "Get person Custom Field from custom field name",
        description = "The API to get list of custom fields of a person by custom field name"
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "The person custom field value retrieved successfully",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Bad incoming request from the client. Check fields in the incoming message.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "404",
                description = "Resource do not exists.(eg: person not found, program manager do not exists)",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "403",
                description = "Resource not in active state.(eg: program manager not active.)",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "500",
                description = "Internal server error. Unable to process request",
                content = @Content
            ),
        }
    )
    @RequestMapping(value = "/{personId}/{programManagerId}/{customFieldId}")
    @ResponseStatus(code = HttpStatus.OK)
    public String getCustomFieldValueByName(
        @PathVariable @Schema(example = "919824561458") String personId,
        @PathVariable @Schema(example = "integra") String programManagerId,
        @PathVariable @Schema(example = "age") String customFieldId
    ) {
        return personApplicationServices.getCustomFieldById(
            personId,
            programManagerId,
            customFieldId
        );
    }
     @Operation(
        summary = "Get person Name",
        description = "The API to get person name"
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "The person name retrieved successfully",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Bad incoming request from the client. Check fields in the incoming message.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "404",
                description = "Resource do not exists.(eg: person not found, program manager do not exists)",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "403",
                description = "Resource not in active state.(eg: program manager not active.)",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "500",
                description = "Internal server error. Unable to process request",
                content = @Content
            ),
        }
    )
    @RequestMapping(value = "/name")
    @ResponseStatus(code = HttpStatus.OK)
    public String getPersonName(@RequestParam @Schema(example = "ibkart") String programManagerId,
        @RequestParam @Schema(example = "03206951-fb77-4607-a9f5-41c2810610e5") String cifNumber ) {
        return personApplicationServices.getName(programManagerId, cifNumber);
    }

    @Operation(
        summary = "Check whether person is active by mobile and program manager",
        description = "The API to check whether person is active based on mobile number and program manager ID"
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "The person status retrieved successfully",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Bad incoming request from the client. Check fields in the incoming message.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "404",
                description = "Resource does not exist (eg: person not found, program manager does not exist)",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "403",
                description = "Resource not in active state (eg: program manager not active)",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "500",
                description = "Internal server error. Unable to process request",
                content = @Content
            ),
        }
    )
    @RequestMapping(value = "/{mobile}/{programManagerId}/isActiveByMobile")
    @ResponseStatus(code = HttpStatus.OK)
    public Boolean isActiveByMobileAndProgramManager(
        @PathVariable @Schema(example = "919824561458") String mobile,
        @PathVariable @Schema(example = "ibkart") String programManagerId
    ) {
        return personApplicationServices.isActiveByMobileAndProgramManager(
            mobile,
            programManagerId
        );
    }

    @Operation(
        summary = "Get CIF Number by mobile and program manager",
        description = "The API to retrieve CIF number based on mobile number and program manager ID"
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "The CIF number retrieved successfully",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Bad incoming request from the client. Check fields in the incoming message.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "404",
                description = "Resource does not exist (eg: person not found by mobile)",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "403",
                description = "Resource not in active state (eg: program manager not active)",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "500",
                description = "Internal server error. Unable to process request",
                content = @Content
            ),
        }
    )
    @RequestMapping(value = "/{mobile}/{programManagerId}/cifNumber")
    @ResponseStatus(code = HttpStatus.OK)
    public String getCifNumberByMobileAndProgramManager(
        @PathVariable @Schema(example = "919824561458") String mobile,
        @PathVariable @Schema(example = "ibkart") String programManagerId
    ) {
        return personApplicationServices.getCifNumberByMobileAndProgramManager(
            mobile,
            programManagerId
        );
    }
    
}
