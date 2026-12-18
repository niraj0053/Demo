package com.integra.customermgmt.application.KYC.Merchant.command;

import com.integra.common.domain.model.Command;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.ToString;

/**
 * ChangeEmailAddressCommand
 */
@ToString
public class ChangeMerchantEmailAddressCommand extends Command{

  @Schema(example = "919824561777")
  private String merchantId;

  @Schema(example = "amitabhachan01@gmail.com")
  private String emailAddress;

  public ChangeMerchantEmailAddressCommand(String tenantId, String username, String emailAddress,
      String merchantId) {
    super();

    this.emailAddress = emailAddress;
    this.merchantId = merchantId;
  }

  public ChangeMerchantEmailAddressCommand() {
    super();
  }

  public String getEmailAddress() {
    return this.emailAddress;
  }

  public void setEmailAddress(String emailAddress) {
    this.emailAddress = emailAddress;
  }

  public String getMerchantId() {
    return merchantId;
  }

  public void setMerchantId(String merchantId) {
    this.merchantId = merchantId;
  }

}
