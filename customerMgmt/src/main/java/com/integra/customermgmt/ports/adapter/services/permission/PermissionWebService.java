package com.integra.customermgmt.ports.adapter.services.permission;

import com.integra.customermgmt.application.Permission.groupPermission.GroupPermissionApplicationService;
import com.integra.customermgmt.application.Permission.groupPermission.commands.AddGroupPersonRegistrationPermissionCommand;
import com.integra.customermgmt.application.Permission.groupPermission.commands.DisableGroupPersonRegistrationPermissionCommand;
import com.integra.customermgmt.application.Permission.groupPermission.commands.EnableGroupPersonRegistrationPermissionCommand;
import com.integra.customermgmt.application.Permission.personPermission.PersonPermissionApplicationService;
import com.integra.customermgmt.application.Permission.personPermission.commands.AddPersonRegistrationPermissionCommand;
import com.integra.customermgmt.application.Permission.personPermission.commands.DisablePersonRegistrationPermissionCommand;
import com.integra.customermgmt.application.Permission.personPermission.commands.EnablePersonRegistrationPermissionCommand;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "customermgmt/permission")
@Tag(
    name = "Permission Service",
    description = "API for managing permissions for persons and groups"
)
/**
 * PermissionWebService is a REST controller that handles permission management
 * operations.
 * It provides endpoints for enabling and disabling person and group
 * permissions.
 */
public class PermissionWebService {

    private final PersonPermissionApplicationService personPermissionApplicationService;
    private final GroupPermissionApplicationService groupPermissionApplicationService;

    public PermissionWebService(
        PersonPermissionApplicationService personPermissionApplicationService,
        GroupPermissionApplicationService groupPermissionApplicationService
    ) {
        this.personPermissionApplicationService =
            personPermissionApplicationService;
        this.groupPermissionApplicationService =
            groupPermissionApplicationService;
    }

    @Operation(
        summary = "Add Group Permission",
        description = "API to Add group permission"
    )
    @ApiResponse(
        responseCode = "201",
        description = "Group permission successfully added.",
        content = @Content
    )
    @ApiResponse(
        responseCode = "500",
        description = "Internal server error. Check logs for more details.",
        content = @Content
    )
    @ApiResponse(
        responseCode = "404",
        description = "Group permission not found.",
        content = @Content
    )
    @ApiResponse(
        responseCode = "400",
        description = "Bad request. Invalid input data.",
        content = @Content
    )
    @RequestMapping(
        value = "/group/addPersonRegister",
        method = RequestMethod.POST
    )
    @ResponseStatus(code = HttpStatus.CREATED)
    public ResponseEntity<Void> addGroupPermission(
        @RequestBody AddGroupPersonRegistrationPermissionCommand command
    ) {
        groupPermissionApplicationService.add(command);
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    /**
     * Enable group permission.
     *
     * @param command the command containing the details for enabling group
     *                permission
     * @return a response entity indicating the result of the operation
     */

    @Operation(
        summary = "Enable Group Permission",
        description = "API to Enable group permission"
    )
    @ApiResponse(
        responseCode = "200",
        description = "Group permission successfully enabled.",
        content = @Content
    )
    @ApiResponse(
        responseCode = "500",
        description = "Internal server error. Check logs for more details.",
        content = @Content
    )
    @ApiResponse(
        responseCode = "404",
        description = "Group permission not found.",
        content = @Content
    )
    @ApiResponse(
        responseCode = "400",
        description = "Bad request. Invalid input data.",
        content = @Content
    )
    @RequestMapping(
        value = "/group/personRegisterEnable",
        method = RequestMethod.PUT
    )
    @ResponseStatus(code = HttpStatus.OK)
    public ResponseEntity<Void> enableGroupPermission(
        @RequestBody EnableGroupPersonRegistrationPermissionCommand command
    ) {
        groupPermissionApplicationService.enablePersonRegistrationt(command);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    /**
     * Disable group permission.
     *
     * @param command the command containing the details for disabling group
     *                permission
     * @return a response entity indicating the result of the operation
     */
    @Operation(
        summary = "Disable Group Permission",
        description = "API to Disable group permission"
    )
    @ApiResponse(
        responseCode = "200",
        description = "Group permission successfully disabled.",
        content = @Content
    )
    @ApiResponse(
        responseCode = "500",
        description = "Internal server error. Check logs for more details.",
        content = @Content
    )
    @ApiResponse(
        responseCode = "404",
        description = "Group permission not found.",
        content = @Content
    )
    @ApiResponse(
        responseCode = "400",
        description = "Bad request. Invalid input data.",
        content = @Content
    )
    @RequestMapping(
        value = "/group/personRegisterDisable",
        method = RequestMethod.PUT
    )
    @ResponseStatus(code = HttpStatus.OK)
    public ResponseEntity<Void> disableGroupPermission(
        @RequestBody DisableGroupPersonRegistrationPermissionCommand command
    ) {
        groupPermissionApplicationService.disablePersonRegistration(command);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    /**
     * Add person permission.
     *
     * @param command the command containing the details for adding person
     *                permission
     * @return a response entity indicating the result of the operation
     */
    @Operation(
        summary = "Add Person Permission",
        description = "API to Add person permission"
    )
    @ApiResponse(
        responseCode = "201",
        description = "Person permission successfully added.",
        content = @Content
    )
    @ApiResponse(
        responseCode = "500",
        description = "Internal server error. Check logs for more details.",
        content = @Content
    )
    @ApiResponse(
        responseCode = "404",
        description = "Person permission not found.",
        content = @Content
    )
    @ApiResponse(
        responseCode = "400",
        description = "Bad request. Invalid input data.",
        content = @Content
    )
    @RequestMapping(
        value = "/person/addPersonRegister",
        method = RequestMethod.POST
    )
    @ResponseStatus(code = HttpStatus.CREATED)
    public ResponseEntity<Void> addPersonPermission(
        @RequestBody AddPersonRegistrationPermissionCommand command
    ) {
        personPermissionApplicationService.add(command);
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    /**
     * Enable person permission.
     *
     * @param command the command containing the details for enabling person
     *                permission
     * @return a response entity indicating the result of the operation
     */
    @Operation(
        summary = "Enable Person Permission",
        description = "API to Enable person permission"
    )
    @ApiResponse(
        responseCode = "200",
        description = "Person permission successfully enabled.",
        content = @Content
    )
    @ApiResponse(
        responseCode = "500",
        description = "Internal server error. Check logs for more details.",
        content = @Content
    )
    @ApiResponse(
        responseCode = "404",
        description = "Person permission not found.",
        content = @Content
    )
    @ApiResponse(
        responseCode = "400",
        description = "Bad request. Invalid input data.",
        content = @Content
    )
    @RequestMapping(
        value = "/person/personRegisterEnable",
        method = RequestMethod.PUT
    )
    @ResponseStatus(code = HttpStatus.OK)
    public ResponseEntity<Void> enablePersonPermission(
        @RequestBody EnablePersonRegistrationPermissionCommand command
    ) {
        personPermissionApplicationService.enablePersonRegistration(command);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    /**
     * Disable person permission.
     *
     * @param command the command containing the details for disabling person
     *                permission
     * @return a response entity indicating the result of the operation
     */
    @Operation(
        summary = "Disable Person Permission",
        description = "API to Disable person permission"
    )
    @ApiResponse(
        responseCode = "200",
        description = "Person permission successfully disabled.",
        content = @Content
    )
    @ApiResponse(
        responseCode = "500",
        description = "Internal server error. Check logs for more details.",
        content = @Content
    )
    @ApiResponse(
        responseCode = "404",
        description = "Person permission not found.",
        content = @Content
    )
    @ApiResponse(
        responseCode = "400",
        description = "Bad request. Invalid input data.",
        content = @Content
    )
    @RequestMapping(
        value = "/person/personRegisterDisable",
        method = RequestMethod.PUT
    )
    @ResponseStatus(code = HttpStatus.OK)
    public ResponseEntity<Void> disablePersonPermission(
        @RequestBody DisablePersonRegistrationPermissionCommand command
    ) {
        personPermissionApplicationService.disablePersonRegistration(command);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
