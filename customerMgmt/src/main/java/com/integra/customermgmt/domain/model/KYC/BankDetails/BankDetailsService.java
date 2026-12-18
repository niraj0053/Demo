package com.integra.customermgmt.domain.model.KYC.BankDetails;

import java.util.List;

public interface BankDetailsService {
    public List<Account> getListOfAccounts(String mobileNumber);

}
