package com.integra.customermgmt.application.KYC.Merchant.query;

import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * PersonMobileNumberDTO
 */
@ToString
@NoArgsConstructor
public class MerchantMobileNumberDTO {

  private String mobileNumber;
  private String mobileCountryCode;

  public MerchantMobileNumberDTO(String mobileNumber,
      String mobileCountryCode) {
    setMobileNumber(mobileNumber);
    setMobileCountryCode(mobileCountryCode);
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

}
