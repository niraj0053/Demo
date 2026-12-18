package com.integra.customermgmt.domain.model.KYC;

import com.integra.common.domain.model.ValueObject;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;
import java.util.Deque;

public class PostalAddress extends ValueObject {

    private String city;
    private String countryCode;
    private String postalCode;
    private String stateProvince;
    private String streetAddress;

    public PostalAddress(
        String aStreetAddress,
        String aCity,
        String aStateProvince,
        String aPostalCode,
        String aCountryCode
    ) {
        super();
        this.setCity(aCity);
        this.setCountryCode(aCountryCode);
        this.setPostalCode(aPostalCode);
        this.setStateProvince(aStateProvince);
        this.setStreetAddress(aStreetAddress);
    }

    public String city() {
        return this.city;
    }

    public String countryCode() {
        return this.countryCode;
    }

    public String postalCode() {
        return this.postalCode;
    }

    public String stateProvince() {
        return this.stateProvince;
    }

    public String streetAddress() {
        return this.streetAddress;
    }

    @Override
    public boolean equals(Object anObject) {
        boolean equalObjects = false;

        if (anObject != null && this.getClass() == anObject.getClass()) {
            PostalAddress typedObject = (PostalAddress) anObject;
            equalObjects =
                this.streetAddress().equals(typedObject.streetAddress()) &&
                this.city().equals(typedObject.city()) &&
                this.stateProvince().equals(typedObject.stateProvince()) &&
                this.postalCode().equals(typedObject.postalCode()) &&
                this.countryCode().equals(typedObject.countryCode());
        }

        return equalObjects;
    }

    @Override
    public int hashCode() {
        int hashCodeValue =
            +(31589 * 227) +
            this.streetAddress().hashCode() +
            this.city().hashCode() +
            this.stateProvince().hashCode() +
            this.postalCode().hashCode() +
            this.countryCode().hashCode();

        return hashCodeValue;
    }

    @Override
    public String toString() {
        return (
            "PostalAddress [streetAddress=" +
            streetAddress +
            ", city=" +
            city +
            ", stateProvince=" +
            stateProvince +
            ", postalCode=" +
            postalCode +
            ", countryCode=" +
            countryCode +
            "]"
        );
    }

    protected PostalAddress() {
        super();
    }

    private void setCity(String aCity) {
        this.assertArgumentNotEmpty(
                aCity,
                DefinedErrorCodes.ErrorCodes.CITY_REQUIRED.toString()
            );
        this.assertArgumentLength(
                aCity,
                1,
                100,
                DefinedErrorCodes.ErrorCodes.CITY_LENGTH_MUST_BE_LESS_THAN_100.toString()
            );

        this.city = aCity;
    }

    private void setCountryCode(String aCountryCode) {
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

    private void setPostalCode(String aPostalCode) {
        this.assertArgumentNotEmpty(
                aPostalCode,
                DefinedErrorCodes.ErrorCodes.POSTAL_CODE_REQUIRED.toString()
            );
        this.assertArgumentLength(
                aPostalCode,
                5,
                12,
                DefinedErrorCodes.ErrorCodes.POSTAL_CODE_LENGTH_MUST_BE_BETWEEN_5_AND_12_DIGIT.toString()
            );

        this.postalCode = aPostalCode;
    }

    private void setStateProvince(String aStateProvince) {
        this.assertArgumentNotEmpty(
                aStateProvince,
                DefinedErrorCodes.ErrorCodes.STATE_PROVINCE_REQUIRED.toString()
            );
        this.assertArgumentLength(
                aStateProvince,
                2,
                100,
                DefinedErrorCodes.ErrorCodes.STATE_PROVINCE_LENGTH_MUST_BE_LESS_THAN_100.toString()
            );

        this.stateProvince = aStateProvince;
    }

    private void setStreetAddress(String aStreetAddress) {
        this.assertArgumentNotEmpty(
                aStreetAddress,
                DefinedErrorCodes.ErrorCodes.STREET_ADDRESS_REQUIRED.toString()
            );
        this.assertArgumentLength(
                aStreetAddress,
                1,
                100,
                DefinedErrorCodes.ErrorCodes.STREET_ADDRESS_LENGTH_MUST_BE_LESS_THAN_100.toString()
            );

        this.streetAddress = aStreetAddress;
    }
}
