package com.integra.customermgmt.domain.model.KYC;

import com.integra.common.domain.model.ValueObject;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;
import java.util.regex.Pattern;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * Account
 */
@ToString
@EqualsAndHashCode
public class Account extends ValueObject {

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
                DefinedErrorCodes.ErrorCodes.ACCOUNT_NUMBER_LENGTH_BETWEEN_9_AND_18_DIGIT.toString()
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
}
