package com.integra.customermgmt.application.KYC.Person.commands;

import com.integra.common.domain.model.Command;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.ToString;

/**
 * ChangePostalAddressCommand
 */
@ToString
public class ChangePersonPostalAddressCommand extends Command {

    @Schema(example = "919824561458")
    private String personId;

    @Schema(example = "ibkart")
    private String programManagerId;

    @Schema(example = "new street address.")
    private String addressStreetAddress;

    @Schema(example = "Bangalore")
    private String addressCity;

    @Schema(example = "Karnataka")
    private String addressStateProvince;

    @Schema(example = "560032", maxLength = 6, minLength = 6)
    private String addressPostalCode;

    @Schema(example = "IN")
    private String addressCountryCode;

    public ChangePersonPostalAddressCommand(
        String tenantId,
        String username,
        String addressStreetAddress,
        String addressCity,
        String addressStateProvince,
        String addressPostalCode,
        String addressCountryCode,
        String personId,
        String programManagerId
    ) {
        super();
        this.setAddressStreetAddress(addressStreetAddress);
        this.setAddressCity(addressCity);
        this.setAddressStateProvince(addressStateProvince);
        this.setAddressPostalCode(addressPostalCode);
        this.setAddressCountryCode(addressCountryCode);
        this.setPersonId(personId);
        this.setProgramManagerId(programManagerId);
    }

    public ChangePersonPostalAddressCommand() {
        super();
    }

    public String getAddressStreetAddress() {
        return this.addressStreetAddress;
    }

    public void setAddressStreetAddress(String addressStreetAddress) {
        this.addressStreetAddress = addressStreetAddress;
    }

    public String getAddressCity() {
        return this.addressCity;
    }

    public void setAddressCity(String addressCity) {
        this.addressCity = addressCity;
    }

    public String getAddressStateProvince() {
        return this.addressStateProvince;
    }

    public void setAddressStateProvince(String addressStateProvince) {
        this.addressStateProvince = addressStateProvince;
    }

    public String getAddressPostalCode() {
        return this.addressPostalCode;
    }

    public void setAddressPostalCode(String addressPostalCode) {
        this.addressPostalCode = addressPostalCode;
    }

    public String getAddressCountryCode() {
        return this.addressCountryCode;
    }

    public void setAddressCountryCode(String addressCountryCode) {
        this.addressCountryCode = addressCountryCode;
    }

    public String getPersonId() {
        return personId;
    }

    public void setPersonId(String personId) {
        this.personId = personId;
    }

    public String getProgramManagerId() {
        return programManagerId;
    }

    public void setProgramManagerId(String programManagerId) {
        this.programManagerId = programManagerId;
    }
}
