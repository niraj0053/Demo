package com.integra.customermgmt.application.KYC.Merchant.command;

import com.integra.common.domain.model.Command;

import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * AddMerchantCommand
 */
@ToString
@NoArgsConstructor
public class AddMerchantCommand extends Command{

  private String merchantId;

  public AddMerchantCommand(String merchantId) {
    this.setMerchantId(merchantId);
  }

  public String getMerchantId() {
    return merchantId;
  }

  public void setMerchantId(String merchantId) {
		this.merchantId = merchantId;
	}

}
