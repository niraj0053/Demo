package com.integra.customermgmt.domain.model.KYC.BankDetails;

/**
 * BankDetailsRepository
 */
public interface BankDetailsRepository {

  public void save(BankDetails aBankDetails);

  public BankDetails findById(String programMngrId, String personId);

  public boolean existsById(String programMngrId, String personId);

}
