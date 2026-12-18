package com.integra.customermgmt.domain.model.KYC;

import com.integra.common.domain.model.ValueObject;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;

public final class ContactInformation extends ValueObject {

    private EmailAddress emailAddress;
    private PostalAddress postalAddress;
    private MobileNumber mobileNumber;

    public ContactInformation(
        EmailAddress anEmailAddress,
        PostalAddress aPostalAddress,
        MobileNumber aMobileNumber
    ) {
        super();
        this.setEmailAddress(anEmailAddress);
        this.setPostalAddress(aPostalAddress);
        this.setMobileNumber(aMobileNumber);
    }

    public ContactInformation changeEmailAddress(EmailAddress anEmailAddress) {
        return new ContactInformation(
            anEmailAddress,
            this.postalAddress(),
            this.mobileNumber()
        );
    }

    public ContactInformation changePostalAddress(
        PostalAddress aPostalAddress
    ) {
        return new ContactInformation(
            this.emailAddress(),
            aPostalAddress,
            this.mobileNumber()
        );
    }

    public ContactInformation changeMobileNumber(MobileNumber aMobileNumber) {
        return new ContactInformation(
            this.emailAddress(),
            this.postalAddress(),
            aMobileNumber
        );
    }

    public EmailAddress emailAddress() {
        return this.emailAddress;
    }

    public PostalAddress postalAddress() {
        return this.postalAddress;
    }

    public MobileNumber mobileNumber() {
        return this.mobileNumber;
    }

    @Override
    public boolean equals(Object anObject) {
        boolean equalObjects = false;

        if (anObject != null && this.getClass() == anObject.getClass()) {
            ContactInformation typedObject = (ContactInformation) anObject;
            equalObjects =
                this.emailAddress().equals(typedObject.emailAddress()) &&
                this.postalAddress().equals(typedObject.postalAddress()) &&
                this.mobileNumber().equals(typedObject.mobileNumber());
        }

        return equalObjects;
    }

    @Override
    public int hashCode() {
        int hashCodeValue =
            +(73213 * 173) +
            this.emailAddress().hashCode() +
            this.postalAddress().hashCode() +
            this.mobileNumber().hashCode();

        return hashCodeValue;
    }

    @Override
    public String toString() {
        return (
            "ContactInformation [emailAddress=" +
            emailAddress +
            ", postalAddress=" +
            postalAddress +
            ", mobileNumber=" +
            mobileNumber +
            "]"
        );
    }

    protected ContactInformation() {
        super();
    }

    private void setEmailAddress(EmailAddress anEmailAddress) {
        this.assertArgumentNotNull(
                anEmailAddress,
                DefinedErrorCodes.ErrorCodes.EMAIL_ADDRESS_REQUIRED.toString()
            );

        this.emailAddress = anEmailAddress;
    }

    private void setPostalAddress(PostalAddress aPostalAddress) {
        this.assertArgumentNotNull(
                aPostalAddress,
                DefinedErrorCodes.ErrorCodes.POSTAL_ADDRESS_REQUIRED.toString()
            );

        this.postalAddress = aPostalAddress;
    }

    private void setMobileNumber(MobileNumber aMobileNumber) {
        this.assertArgumentNotNull(
                aMobileNumber,
               DefinedErrorCodes.ErrorCodes.MOBILE_NUMBER_REQUIRED.toString()
            );
        this.mobileNumber = aMobileNumber;
    }
}
