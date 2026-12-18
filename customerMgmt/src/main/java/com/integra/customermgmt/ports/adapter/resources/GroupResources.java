package com.integra.customermgmt.ports.adapter.resources;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.integra.customermgmt.application.Group.GroupApplicationServices;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping(value = "customermgmt/", method = RequestMethod.GET)
@Tag(name = "Group Resource", description = "API to provide access to the Group domain model. Meant only for the consumption in between microservices.")
public class GroupResources {

	private GroupApplicationServices groupApplicationServices;

	protected GroupResources(GroupApplicationServices groupApplicationServices) {
		super();
		this.groupApplicationServices = groupApplicationServices;
	}

	@RequestMapping(value = "/group")
	public Boolean isGroupPresent(@RequestParam @Schema(example = "Merchant") String groupId,
			@RequestParam @Schema(example = "ibkart") String programMngrId) {
		return groupApplicationServices.isPresent(groupId, programMngrId);
	}
}
