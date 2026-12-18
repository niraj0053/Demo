package com.integra.customermgmt.ports.adapter.services;

import com.integra.customermgmt.application.Group.GroupApplicationServices;
import com.integra.customermgmt.application.Group.command.AddGroupCommand;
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
@RequestMapping(value = "customermgmt/group")
@Tag(
    name = "Group Services",
    description = "The group services provide API to create and manage groups."
)
public class GroupServices {

    private GroupApplicationServices groupApplicationServices;

    protected GroupServices(GroupApplicationServices groupApplicationServices) {
        super();
        this.groupApplicationServices = groupApplicationServices;
    }

    @Operation(
        summary = "Add a Group",
        description = "The API to add a group. Each group represents the type of user."
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "201",
                description = "The group added successfully",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Bad incoming request from the client. Check fields in the incoming message.",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "403",
                description = "Resource not in active state.(eg: program manager not active.)",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "404",
                description = "Resource not exists.(eg: program manager do not exists.)",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "500",
                description = "Internal server error. Unable to process request",
                content = @Content
            ),
        }
    )
    @RequestMapping(value = "/", method = RequestMethod.POST)
    @ResponseStatus(code = HttpStatus.CREATED)
    public ResponseEntity<Void> createTag(
        @RequestBody AddGroupCommand command
    ) {
        groupApplicationServices.addGroup(command);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
