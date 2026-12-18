package com.integra.customermgmt.application.KYC.Person.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * PersonDetailsRequestDTO
 */
@ToString
@NoArgsConstructor
public class GetPersonDetailsDTO {

  @Schema(example = "9824561458", minLength = 10, maxLength = 10)
  private String personMobileNumber;

  @Schema(example = "91", minLength = 2, maxLength = 2)
  private String personMobileCountryCode;

  public GetPersonDetailsDTO(String personMobileNumber,
      String personMobileCountryCode) {
    setPersonMobileNumber(personMobileNumber);
    setPersonMobileCountryCode(personMobileCountryCode);
  }

  public String getPersonMobileNumber() {
    return personMobileNumber;
  }

  public void setPersonMobileNumber(String personMobileNumber) {
    this.personMobileNumber = personMobileNumber;
  }

  public String getPersonMobileCountryCode() {
    return personMobileCountryCode;
  }

  public void setPersonMobileCountryCode(String personMobileCountryCode) {
    this.personMobileCountryCode = personMobileCountryCode;
  }

}
