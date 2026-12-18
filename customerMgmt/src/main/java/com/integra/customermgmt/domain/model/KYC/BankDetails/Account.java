package com.integra.customermgmt.domain.model.KYC.BankDetails;

import com.integra.common.domain.model.ValueObject;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;

/**
 * Account
 */
public final class Account extends ValueObject {

    private String accountNumber;
    private String ifscCode;

    public Account(String aAccountNumber, String anIfscCode) {
        super();
        this.setAccountNumber(aAccountNumber);
        this.setIfscNumber(anIfscCode);
    }

    protected Account() {
        super();
    }

    public String accountNumber() {
        return this.accountNumber;
    }

    public String ifscCode() {
        return this.ifscCode;
    }

    private void setAccountNumber(String aAccountNumber) {
        this.assertArgumentNotEmpty(
                aAccountNumber,
                DefinedErrorCodes.ErrorCodes.ACCOUNT_NUMBER_REQUIRED.toString()
            );
        this.assertArgumentLength(
                aAccountNumber,
                9,
                18,
                //   "The account number must be 7-18 digit long"
                DefinedErrorCodes.ErrorCodes.ACCOUNT_NUMBER_LENGTH_BETWEEN_7_AND_18_DIGIT.toString()
            );
        this.accountNumber = aAccountNumber;
    }

    private void setIfscNumber(String anIfscCode) {
        this.assertArgumentNotEmpty(
                anIfscCode,
                DefinedErrorCodes.ErrorCodes.IFSC_CODE_REQUIRED.toString()
            );
        this.assertArgumentLength(
                anIfscCode,
                11,
                11,
                DefinedErrorCodes.ErrorCodes.IFSC_CODE_LENGTH_SHOULD_BE_11.toString()
            );

        this.ifscCode = anIfscCode;
    }

    @Override
    public boolean equals(Object anObject) {
        boolean equalObjects = false;

        if (anObject != null && this.getClass() == anObject.getClass()) {
            Account typedObject = (Account) anObject;
            equalObjects =
                this.accountNumber().equals(typedObject.accountNumber()) &&
                this.ifscCode().equals(typedObject.ifscCode());
        }

        return equalObjects;
    }

    @Override
    public int hashCode() {
        int hashCodeValue =
            +(17861 * 179) +
            this.accountNumber().hashCode() +
            this.ifscCode().hashCode();

        return hashCodeValue;
    }

    @Override
    public String toString() {
        return (
            "Account [accountNumber=" +
            accountNumber +
            ", ifscCode=" +
            this.ifscCode +
            "]"
        );
    }
}
