package com.integra.customermgmt.domain.model.KYC;

import com.integra.common.domain.model.ValueObject;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;

/**
 * MobileNumber
 */
public final class MobileNumber extends ValueObject {

    String number;
    String countryCode;

    public MobileNumber(String aNumber, String aCountryCode) {
        super();
        this.setNumber(aNumber);
        this.setCountryCode(aCountryCode);
    }

    private void setCountryCode(String aCountryCode) {
        this.assertAgrumentNumeric(
                aCountryCode,
                DefinedErrorCodes.ErrorCodes.COUNTRY_CODE_MUST_BE_NUMERIC.toString()
            );
        this.assertArgumentNotEmpty(
                aCountryCode,
                DefinedErrorCodes.ErrorCodes.COUNTRY_CODE_REQUIRED.toString()
            );
        this.assertArgumentLength(
                aCountryCode,
                2,
                2,
                DefinedErrorCodes.ErrorCodes.COUNTRY_CODE_LENGTH_MUST_BE_2_DIGIT.toString()
            );
        this.countryCode = aCountryCode;
    }

    private void setNumber(String aNumber) {
        this.assertAgrumentNumeric(
                aNumber,
                DefinedErrorCodes.ErrorCodes.MOBILE_NUMBER_MUST_BE_NUMERIC.toString()
            );
        this.assertArgumentNotEmpty(
                aNumber,
                DefinedErrorCodes.ErrorCodes.MOBILE_NUMBER_REQUIRED.toString()
            );
        this.assertArgumentLength(
                aNumber,
                10,
                10,
                DefinedErrorCodes.ErrorCodes.MOBILE_NUMBER_LENGTH_MUST_BE_10_DIGIT.toString()
            );
        this.number = aNumber;
    }

    public String number() {
        return this.number;
    }

    public String countryCode() {
        return this.countryCode;
    }

    @Override
    public boolean equals(Object anObject) {
        boolean equalObjects = false;

        if (anObject != null && this.getClass() == anObject.getClass()) {
            MobileNumber typedObject = (MobileNumber) anObject;
            equalObjects =
                this.countryCode().equals(typedObject.countryCode()) &&
                this.number().equals(typedObject.number());
        }

        return equalObjects;
    }

    @Override
    public int hashCode() {
        int hashCodeValue =
            +(17861 * 179) +
            this.countryCode().hashCode() +
            this.number().hashCode();

        return hashCodeValue;
    }

    @Override
    public String toString() {
        return (
            "MobileNumber [countryCode=" +
            this.countryCode() +
            " , number=" +
            this.number() +
            "]"
        );
    }

    protected MobileNumber() {
        super();
    }
}
