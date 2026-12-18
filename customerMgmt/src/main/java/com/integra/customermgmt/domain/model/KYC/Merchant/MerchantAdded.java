package com.integra.customermgmt.domain.model.KYC.Merchant;

import java.util.Date;

import com.integra.common.domain.model.DomainEvent;

import lombok.ToString;

/**
 * MerchantAdded
 */
@ToString
public class MerchantAdded implements DomainEvent {

  private Merchant merchant;
  private int eventVersion;
  private Date occurredOn;

  public MerchantAdded(Merchant aMerchant) {

    super();
    this.merchant = aMerchant;
    this.eventVersion = 1;
    this.occurredOn = new Date();
  }

  public Merchant merchant() {
    return this.merchant;
  }

  @Override
  public int eventVersion() {
    return this.eventVersion;
  }

  @Override
  public Date occurredOn() {
    return this.occurredOn;
  }

}
