package com.integra.customermgmt.application.KYC.Merchant.command;

import com.integra.common.domain.model.Command;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.ToString;

/**
 * ChangeFullName
 */
@ToString
public class ChangeMerchantNameCommand extends Command{

  @Schema(example = "amitaabTheMerchant")
  private String name;

  @Schema(example = "919824561777")
  private String merchanId;

  public ChangeMerchantNameCommand() {
    super();
  }

  public ChangeMerchantNameCommand(String aName, String merchanId) {
    super();
    this.setName(name);
    this.merchanId = merchanId;
  }

  public String getMerchanId() {
    return merchanId;
  }

  public void setMerchanId(String merchanId) {
    this.merchanId = merchanId;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

}
