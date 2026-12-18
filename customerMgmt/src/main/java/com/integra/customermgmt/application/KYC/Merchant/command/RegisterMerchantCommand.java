package com.integra.customermgmt.application.KYC.Merchant.command;

import com.integra.common.domain.model.Command;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * AddMerchantCommand
 */
@ToString
@NoArgsConstructor
public class RegisterMerchantCommand extends Command{

  @Schema(example = "amitabhachan@gmail.com")
  private String emailAddress;

  @Schema(example = "merchant street address")
  private String addressStreetAddress;

  @Schema(example = "Mumbai")
  private String addressCity;

  @Schema(example = "Maharashtra")
  private String addressStateProvince;

  @Schema(example = "560672", maxLength = 6, minLength = 6)
  private String addressPostalCode;

  @Schema(example = "IN")
  private String addressCountryCode;

  @Schema(example = "9824561777", minLength = 10, maxLength = 10)
  private String mobileNumber;

  @Schema(example = "91", minLength = 2, maxLength = 2)
  private String mobileCountryCode;

  @Schema(example = "Amitab Bhachan")
  private String merchantName;

  @Schema(example = "967710110003030", minLength = 9, maxLength = 18)
  private String merchantSettlementAccountNo;

  @Schema(example = "SBIN0002468", maxLength = 11, minLength = 11)
  private String merchantSettlementIfscCode;

  @Schema(example = "ibkart")
  private String programManagerId;

  public RegisterMerchantCommand(

      String emainAddress,
      String addressStreetAddress,
      String addressCity,
      String addressStateProvince,
      String addressPostalCode,
      String addressCountryCode,
      String mobileNumber,
      String mobileCountryCode,
      String merchantName,
      String merchantSettlementAccountNo,
      String merchantSettlementIfscCode,
      String programManagerId) {
    this.setEmailAddress(emailAddress);
    this.setAddressStreetAddress(addressStreetAddress);
    this.setAddressCity(addressCity);
    this.setAddressStateProvince(addressStateProvince);
    this.setAddressPostalCode(addressPostalCode);
    this.setAddressCountryCode(addressCountryCode);
    this.setMobileNumber(mobileNumber);
    this.setMobileCountryCode(mobileCountryCode);
    this.setMerchantName(merchantName);
    this.setMerchantSettlementAccountNo(merchantSettlementAccountNo);
    this.setMerchantSettlementIfscCode(merchantSettlementIfscCode);
    this.setProgramManagerId(programManagerId);
  }

  public String getMerchantName() {
    return merchantName;
  }

  public void setMerchantName(String merchantName) {
    this.merchantName = merchantName;
  }

  public String getMerchantSettlementAccountNo() {
    return merchantSettlementAccountNo;
  }

  public void setMerchantSettlementAccountNo(String merchantSettlementAccountNo) {
    this.merchantSettlementAccountNo = merchantSettlementAccountNo;
  }

  public String getMerchantSettlementIfscCode() {
    return merchantSettlementIfscCode;
  }

  public void setMerchantSettlementIfscCode(String merchantSettlementIfscCode) {
    this.merchantSettlementIfscCode = merchantSettlementIfscCode;
  }

  public String getEmailAddress() {
    return emailAddress;
  }

  public void setEmailAddress(String emailAddress) {
    this.emailAddress = emailAddress;
  }

  public String getAddressStreetAddress() {
    return addressStreetAddress;
  }

  public void setAddressStreetAddress(String addressStreetAddress) {
    this.addressStreetAddress = addressStreetAddress;
  }

  public String getAddressCity() {
    return addressCity;
  }

  public void setAddressCity(String addressCity) {
    this.addressCity = addressCity;
  }

  public String getAddressStateProvince() {
    return addressStateProvince;
  }

  public void setAddressStateProvince(String addressStateProvince) {
    this.addressStateProvince = addressStateProvince;
  }

  public String getAddressPostalCode() {
    return addressPostalCode;
  }

  public void setAddressPostalCode(String addressPostalCode) {
    this.addressPostalCode = addressPostalCode;
  }

  public String getAddressCountryCode() {
    return addressCountryCode;
  }

  public void setAddressCountryCode(String addressCountryCode) {
    this.addressCountryCode = addressCountryCode;
  }

  public String getMobileNumber() {
    return mobileNumber;
  }

  public void setMobileNumber(String mobileNumber) {
    this.mobileNumber = mobileNumber;
  }

  public String getMobileCountryCode() {
    return mobileCountryCode;
  }

  public void setMobileCountryCode(String mobileCountryCode) {
    this.mobileCountryCode = mobileCountryCode;
  }

  public String getProgramManagerId() {
    return programManagerId;
  }

  public void setProgramManagerId(String programManagerId) {
    this.programManagerId = programManagerId;
  }

}
