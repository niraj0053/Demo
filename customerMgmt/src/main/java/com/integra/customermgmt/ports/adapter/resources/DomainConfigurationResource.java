package com.integra.customermgmt.ports.adapter.resources;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.integra.customermgmt.application.DomainConfiguration.DomainConfigurationApplicationService;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping(value = "customermgmt/domainConfifuration", method = RequestMethod.GET)
@Tag(name = "Domain Configuration Resource", description = "API to provide access to the domain configurations. Meant only for the consumption in between microservices.")
public class DomainConfigurationResource {

	private DomainConfigurationApplicationService applicationService;

	protected DomainConfigurationResource(DomainConfigurationApplicationService applicationService) {
		super();
		this.applicationService = applicationService;
	}

	@RequestMapping(value = "/isExists")
	public Boolean isDomainConfigurationPresent() {

		return applicationService.isDomainConfigurationPresent();
	}
}
