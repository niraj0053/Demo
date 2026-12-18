package com.integra.customermgmt.application.KYC.Person.query;

import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * PersonMobileNumberDTO
 */
@ToString
@NoArgsConstructor
public class PersonMobileNumberDTO {

  private String mobileNumber;
  private String mobileCountryCode;

  public PersonMobileNumberDTO(String mobileNumber,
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
