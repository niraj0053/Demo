package com.integra.customermgmt.application.KYC.Person.commands;

import com.integra.common.domain.model.Command;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Map;
import lombok.ToString;

/**
 * RegisterPersonCommand
 */
@ToString
public class RegisterPersonCommand extends Command {

    @Schema(example = "88655489")
    private String personId;

    @Schema(example = "alluarjun@integramicro.com")
    private String emailAddress;

    @Schema(example = "Allu arjun street address.")
    private String addressStreetAddress;

    @Schema(example = "Hyderabad")
    private String addressCity;

    @Schema(example = "Telangana")
    private String addressStateProvince;

    @Schema(example = "562332", maxLength = 6, minLength = 6)
    private String addressPostalCode;

    @Schema(example = "IN")
    private String addressCountryCode;

    @Schema(example = "9824561458", minLength = 10, maxLength = 10)
    private String mobileNumber;

    @Schema(example = "91", minLength = 2, maxLength = 2)
    private String mobileCountryCode;

    @Schema(example = "Allu")
    private String firstName;

    @Schema(example = "Arjun")
    private String lastName;

    @Schema(example = "967710110006162", minLength = 9, maxLength = 18)
    private String settlementAccountNo;

    @Schema(example = "ICIC0002468", maxLength = 11, minLength = 11)
    private String settlementAccountIfscCode;

    @Schema(example = "ibkart")
    private String programManagerId;

    @Schema(example = "Merchant")
    private String groupId;

    @Schema(example = "{ \"State\" : [\"KA\", \"MH\", \"HP\"] }")
    private Map<String, Object> customFields;

    @Schema(example = "7376183912")
    private String brokerId;

    public RegisterPersonCommand(
        String personId,
        String emailAddress,
        String secondaryTelephone,
        String addressStreetAddress,
        String addressCity,
        String addressStateProvince,
        String addressPostalCode,
        String addressCountryCode,
        String mobileNumber,
        String mobileCountryCode,
        String firstName,
        String lastName,
        String settlementAccountNo,
        String settlementAccountIfscCode,
        Map<String, Object> customFields,
        String programManagerId,
        String groupId,
        String brokerId
    ) {
        super();
        this.personId = personId;
        this.emailAddress = emailAddress;
        this.addressStreetAddress = addressStreetAddress;
        this.addressCity = addressCity;
        this.addressStateProvince = addressStateProvince;
        this.addressPostalCode = addressPostalCode;
        this.addressCountryCode = addressCountryCode;
        this.mobileNumber = mobileNumber;
        this.mobileCountryCode = mobileCountryCode;
        this.firstName = firstName;
        this.lastName = lastName;
        this.settlementAccountNo = settlementAccountNo;
        this.settlementAccountIfscCode = settlementAccountIfscCode;
        this.programManagerId = programManagerId;
        this.groupId = groupId;
        this.customFields = customFields;
        this.brokerId = brokerId;
    }

    public RegisterPersonCommand() {
        super();
    }

    public String getEmailAddress() {
        return this.emailAddress;
    }

    public void setEmailAddress(String emailAddress) {
        this.emailAddress = emailAddress;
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

    public String getMobileNumber() {
        return this.mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }

    public String getMobileCountryCode() {
        return this.mobileCountryCode;
    }

    public void setMobileCountryCode(String mobileCountryCode) {
        this.mobileCountryCode = mobileCountryCode;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getSettlementAccountNo() {
        return settlementAccountNo;
    }

    public void setSettlementAccountNo(String settlementAccountNo) {
        this.settlementAccountNo = settlementAccountNo;
    }

    public String getSettlementAccountIfscCode() {
        return settlementAccountIfscCode;
    }

    public void setSettlementAccountIfscCode(String settlementAccountIfscCode) {
        this.settlementAccountIfscCode = settlementAccountIfscCode;
    }

    public String getProgramManagerId() {
        return programManagerId;
    }

    public void setProgramManagerId(String programManagerId) {
        this.programManagerId = programManagerId;
    }

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public Map<String, Object> getCustomFields() {
        return customFields;
    }

    public void setCustomFields(Map<String, Object> customFields) {
        this.customFields = customFields;
    }

    public String getPersonId() {
        return personId;
    }

    public void setPersonId(String personId) {
        this.personId = personId;
    }

    public void setBrokerId(String brokerId) {
        this.brokerId = brokerId;
    }

    public String getBrokerId() {
        return brokerId;
    }
}
