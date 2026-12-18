package com.integra.customermgmt.application.KYC.Person.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * PersonDetailsDTO
 */
@ToString
@NoArgsConstructor
public class PersonDetailsDTO {

  @Schema(example = "918865548758")
  private String personId;

  @Schema(example = "3131969d-b23f-4e0e-8a8d-3d39f62e726e", description = "UUIDv4")
  private String cifNumber;

  @Schema(example = "ibkart")
  private String programMngrId;

  public PersonDetailsDTO(String personId, String cifNumber,
      String programMngrId) {
    setPersonId(personId);
    setCifNumber(cifNumber);
    setProgramMngrId(programMngrId);
  }

  public String getPersonId() {
    return personId;
  }

  public void setPersonId(String personId) {
    this.personId = personId;
  }

  public String getCifNumber() {
    return cifNumber;
  }

  public void setCifNumber(String cifNumber) {
    this.cifNumber = cifNumber;
  }

  public String getProgramMngrId() {
    return programMngrId;
  }

  public void setProgramMngrId(String programMngrId) {
    this.programMngrId = programMngrId;
  }

}
