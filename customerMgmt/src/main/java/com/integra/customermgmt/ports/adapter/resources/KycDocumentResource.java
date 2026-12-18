package com.integra.customermgmt.ports.adapter.resources;

import com.integra.customermgmt.application.KYC.KYCApplicationServices;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * KycDocumentResource
 */
@RestController
@RequestMapping(value = "customermgmt/kycdocument", method = RequestMethod.GET)
@Tag(
    name = "Kyc document Resource",
    description = "API to provide access to the kyc document domain model. Meant only for the consumption in between microservices."
)
public class KycDocumentResource {

    private KYCApplicationServices applicationServices;

    public KycDocumentResource(KYCApplicationServices applicationServices) {
        this.applicationServices = applicationServices;
    }

    @RequestMapping(value = "/{programManagerId}/{cifNumber}/kycType")
    @ResponseStatus(code = HttpStatus.OK)
    public String getKycType(
        @PathVariable String cifNumber,
        @PathVariable String programManagerId
    ) {
        return applicationServices.getKycType(cifNumber, programManagerId);
    }
}
