package com.integra.customermgmt.domain.model.KYC.Merchant;

/**
 * MerchantRepository
 */
public interface MerchantRepository {

  public void save(Merchant aMerchant);

  public Merchant merchantOfId(MerchantId aMerchantId);

  public Boolean existsById(MerchantId aMerchantId);
}
