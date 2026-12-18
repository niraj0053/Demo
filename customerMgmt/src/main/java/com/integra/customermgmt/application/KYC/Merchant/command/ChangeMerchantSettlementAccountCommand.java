package com.integra.customermgmt.application.KYC.Merchant.command;

import com.integra.common.domain.model.Command;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.ToString;

/**
 * ChangeBankDetails
 */
@ToString
public class ChangeMerchantSettlementAccountCommand extends Command{

  @Schema(example = "967710110003555", minLength = 9, maxLength = 18)
  private String accountNumber;

  @Schema(example = "SBIN0002468", maxLength = 11, minLength = 11)
  private String accountIfsc;

  @Schema(example = "919824561777")
  private String merchantId;

  public ChangeMerchantSettlementAccountCommand() {
    super();
  }

  public ChangeMerchantSettlementAccountCommand(String accountNumber, String accountIfsc,
      String merchantId) {
    this.accountNumber = accountNumber;
    this.accountIfsc = accountIfsc;
    this.merchantId = merchantId;
  }

  public String getAccountNumber() {
    return accountNumber;
  }

  public void setAccountNumber(String accountNumber) {
    this.accountNumber = accountNumber;
  }

  public String getAccountIfsc() {
    return accountIfsc;
  }

  public void setAccountIfsc(String accountIfsc) {
    this.accountIfsc = accountIfsc;
  }

  public String getMerchantId() {
    return merchantId;
  }

  public void setMerchantId(String merchantId) {
    this.merchantId = merchantId;
  }

}
