package com.integra.customermgmt.domain.model.KYC.BankDetails;

import java.util.List;
import org.springframework.stereotype.Service;
import com.integra.common.AssertionConcern;
import com.integra.common.domain.model.DomainEvent;
import com.integra.common.domain.model.ResultWithDomainEvent;
import com.integra.customermgmt.domain.model.ProgramManagerId;
import com.integra.customermgmt.domain.model.KYC.MobileNumber;
import com.integra.customermgmt.domain.model.KYC.BankDetails.event.BankDetailsAddedEvent;
import com.integra.customermgmt.domain.model.KYC.Person.PersonID;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;

@Service
public class BankDetailsDomainService extends AssertionConcern {

        private final BankDetailsService bankDetailsService;
        private final BankDetailsRepository bankDetailsRepository;

        public BankDetailsDomainService(BankDetailsService bankDetailsService,
                        BankDetailsRepository bankDetailsRepository) {
                this.bankDetailsService = bankDetailsService;
                this.bankDetailsRepository = bankDetailsRepository;
        }

        public List<DomainEvent> registerBankDetails(
                        ProgramManagerId programManagerId,
                        MobileNumber mobileNumber,
                        PersonID personID) {

                List<Account> allAccounts = bankDetailsService.getListOfAccounts(mobileNumber.number());

                this.assertArgumentNotNull(allAccounts,
                                DefinedErrorCodes.ErrorCodes.BANK_DETAILS_NOT_FOUND.toString());

                BankDetails bankDetails = createBankDetails(allAccounts, programManagerId, personID);

                ResultWithDomainEvent<BankDetails, BankDetailsAddedEvent> resultWithEvent = BankDetails.add(
                                bankDetails.accounts(),
                                bankDetails.bankDetailsID(),
                                bankDetails.personID(),
                                bankDetails.programManagerId(),
                                bankDetails.primaryAccountNumber(),
                                bankDetails.primaryIfscCode());

                bankDetailsRepository.save(resultWithEvent.result);

                return List.of(resultWithEvent.event);
        }

        private BankDetails createBankDetails(List<Account> accounts,
                        ProgramManagerId programManagerId,
                        PersonID personID) {
                return new BankDetails(
                                accounts,
                                personID,
                                programManagerId,
                                getPrimaryAccountNumber(accounts),
                                getPrimaryIfscCode(accounts));
        }

        private String getPrimaryAccountNumber(List<Account> accounts) {
                return accounts.isEmpty() ? null : accounts.get(0).accountNumber();
        }

        private String getPrimaryIfscCode(List<Account> accounts) {
                return accounts.isEmpty() ? null : accounts.get(0).ifscCode();
        }

        public void assertAccountExists(List<Account> accounts, String accountNumber, String ifscCode) {
                boolean pairExists = false;
                boolean accountNumberExists = false;
                boolean ifscCodeExists = false;

                for (Account account : accounts) {
                        if (account.accountNumber().equals(accountNumber) && account.ifscCode().equals(ifscCode)) {
                                pairExists = true;
                                break;
                        }
                        if (account.accountNumber().equals(accountNumber)) {
                                accountNumberExists = true;
                        }
                        if (account.ifscCode().equals(ifscCode)) {
                                ifscCodeExists = true;
                        }
                }
                this.assertArgumentFalse(ifscCodeExists,
                                DefinedErrorCodes.ErrorCodes.ACCOUNT_NUMBER_NOT_MATCHING_WITH_IFSC_CODE.toString());

                this.assertArgumentFalse(accountNumberExists,
                                DefinedErrorCodes.ErrorCodes.IFSC_CODE_NOT_MATCHING_WITH_ACCOUNT_NUMBER.toString());

                this.assertArgumentTrue(pairExists,
                                DefinedErrorCodes.ErrorCodes.ACCOUNT_IFSC_CODE_PAIR_NOT_EXISTS.toString());

        }
}
