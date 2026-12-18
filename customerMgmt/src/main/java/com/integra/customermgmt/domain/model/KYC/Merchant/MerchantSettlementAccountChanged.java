package com.integra.customermgmt.domain.model.KYC.Merchant;

import java.util.Date;

import com.integra.common.domain.model.DomainEvent;

import lombok.ToString;

/**
 * SettlementAccountChanged
 */
@ToString
public class MerchantSettlementAccountChanged implements DomainEvent {

  private int eventVersion;
  private Merchant merchant;
  private Date occurredOn;

  public MerchantSettlementAccountChanged(Merchant aMerchant) {
    super();

    this.eventVersion = 1;
    this.merchant = aMerchant;
    this.occurredOn = new Date();
  }

  @Override
  public int eventVersion() {
    return this.eventVersion;
  }

  public Merchant merchant() {
    return this.merchant;
  }

  @Override
  public Date occurredOn() {
    return this.occurredOn;
  }

}
