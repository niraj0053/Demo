package com.integra.customermgmt.domain.model.KYC.BankDetails;

import java.util.List;
import java.util.UUID;

import com.integra.common.domain.model.Entity;
import com.integra.common.domain.model.ResultWithDomainEvent;
import com.integra.customermgmt.domain.model.ProgramManagerId;
import com.integra.customermgmt.domain.model.KYC.BankDetails.event.BankDetailsAddedEvent;
import com.integra.customermgmt.domain.model.KYC.BankDetails.event.PrimaryBankAccountDetailsChangedEvent;
import com.integra.customermgmt.domain.model.KYC.Person.PersonID;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;

/**
 * BankDetails
 */
public class BankDetails extends Entity {

    private BankDetailsID bankDetailsID;
    private ProgramManagerId programManagerId;
    private List<Account> accounts;
    private PersonID personID;
    private String primaryAccountNumber;
    private String primaryIfscCode;

    protected BankDetails() {
        super();
    }

    protected BankDetails(
            List<Account> accounts,
            PersonID aPersonID,
            ProgramManagerId aProgramManagerId,
            String aPrimaryAccountNumber,
            String aPrimaryIfscCode) {
        this();
        this.setAccounts(accounts);
        this.setBankDetailsID(new BankDetailsID(UUID.randomUUID().toString()));
        this.setPersonID(aPersonID);
        this.setProgramManagerId(aProgramManagerId);
        this.setPrimaryAccountNumber(aPrimaryAccountNumber);
        this.setPrimaryIfscCode(aPrimaryIfscCode);
    }

    public static ResultWithDomainEvent<BankDetails, BankDetailsAddedEvent> add(
            List<Account> accounts,
            BankDetailsID aBankDetailsID,
            PersonID aPersonID,
            ProgramManagerId aProgramManagerId,
            String aPrimaryAccountNumber,
            String aPrimaryIfscCode) {
        BankDetails bankDetails = new BankDetails(
                accounts,
                aPersonID,
                aProgramManagerId,
                aPrimaryAccountNumber,
                aPrimaryIfscCode);

        BankDetailsAddedEvent event = new BankDetailsAddedEvent(bankDetails);
        return new ResultWithDomainEvent<>(
                bankDetails,
                event);
    }

    public PrimaryBankAccountDetailsChangedEvent changePrimaryAccount(String newAccountNumber, String newIfscCode) {
        this.setPrimaryAccountNumber(newAccountNumber);
        this.setPrimaryIfscCode(newIfscCode);
        return new PrimaryBankAccountDetailsChangedEvent(
            new BankDetails(
                this.accounts,
                this.personID,
                this.programManagerId,
                newAccountNumber,
                newIfscCode)
        );
    }

    public List<Account> accounts() {
        return this.accounts;
    }

    public BankDetailsID bankDetailsID() {
        return this.bankDetailsID;
    }

    public PersonID personID() {
        return this.personID;
    }

    public ProgramManagerId programManagerId() {
        return this.programManagerId;
    }

    public String primaryAccountNumber() {
        return this.primaryAccountNumber;
    }

    public String primaryIfscCode() {
        return this.primaryIfscCode;
    }

    protected void setAccounts(List<Account> accounts) {
        this.assertArgumentNotNull(
                accounts,
                DefinedErrorCodes.ErrorCodes.ACCOUNT_REQUIRED.toString());
        this.accounts = accounts;
    }

    protected void setBankDetailsID(BankDetailsID aBankDetailsID) {
        this.assertArgumentNotNull(
                aBankDetailsID,
                DefinedErrorCodes.ErrorCodes.BANK_DETAILS_ID_REQUIRED.toString());
        this.bankDetailsID = aBankDetailsID;
    }

    protected void setPersonID(PersonID aPersonID) {
        this.assertArgumentNotNull(
                aPersonID,
                DefinedErrorCodes.ErrorCodes.PERSON_ID_REQUIRED.toString());
        this.personID = aPersonID;
    }

    protected void setPrimaryAccountNumber(String aPrimaryAccountNumber) {
        this.assertArgumentNotEmpty(
                aPrimaryAccountNumber,
                DefinedErrorCodes.ErrorCodes.PRIMARY_ACCOUNT_NUMBER_REQUIRED.toString());
        this.primaryAccountNumber = aPrimaryAccountNumber;
    }

    protected void setPrimaryIfscCode(String aPrimaryIfscCode) {
        this.assertArgumentNotEmpty(
                aPrimaryIfscCode,
                DefinedErrorCodes.ErrorCodes.PRIMARY_IFSC_CODE_REQUIRED.toString());
        this.primaryIfscCode = aPrimaryIfscCode;
    }

    protected void setProgramManagerId(ProgramManagerId aProgramManagerId) {
        this.assertArgumentNotNull(
                aProgramManagerId,
                DefinedErrorCodes.ErrorCodes.PROGRAM_MANAGER_ID_REQUIRED.toString());
        this.programManagerId = aProgramManagerId;
    }

    @Override
    public boolean equals(Object anObject) {
        boolean equalObjects = false;

        if (anObject != null && this.getClass() == anObject.getClass()) {
            BankDetails typedObject = (BankDetails) anObject;
            equalObjects = this.accounts().equals(typedObject.accounts()) &&
                    this.bankDetailsID().equals(typedObject.bankDetailsID());
        }

        return equalObjects;
    }

    @Override
    public int hashCode() {
        int hashCodeValue = +(17861 * 179) +
                this.accounts().hashCode() +
                this.bankDetailsID().hashCode();

        return hashCodeValue;
    }

    @Override
    public String toString() {
        return ("BankDetails [account=" +
                accounts +
                ", bankDetailsID=" +
                bankDetailsID +
                ", personID=" +
                personID +
                "]");
    }
}
