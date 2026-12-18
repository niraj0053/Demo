package com.integra.customermgmt.domain.model.KYC;

import com.integra.common.domain.model.ValueObject;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;
import java.util.regex.Pattern;

public final class EmailAddress extends ValueObject {

    private String address;

    public EmailAddress(String anAddress) {
        super();
        this.setAddress(anAddress);
    }

    public String address() {
        return this.address;
    }

    @Override
    public boolean equals(Object anObject) {
        boolean equalObjects = false;

        if (anObject != null && this.getClass() == anObject.getClass()) {
            EmailAddress typedObject = (EmailAddress) anObject;
            equalObjects = this.address().equals(typedObject.address());
        }
        return equalObjects;
    }

    @Override
    public int hashCode() {
        int hashCodeValue = +(17861 * 179) + this.address().hashCode();

        return hashCodeValue;
    }

    @Override
    public String toString() {
        return "EmailAddress [address=" + address + "]";
    }

    protected EmailAddress() {
        super();
    }

    private void setAddress(String anAddress) {
        this.assertArgumentNotEmpty(
                anAddress,
                DefinedErrorCodes.ErrorCodes.EMAIL_ADDRESS_REQUIRED.toString()
            );
        this.assertArgumentLength(
                anAddress,
                1,
                100,
                DefinedErrorCodes.ErrorCodes.EMAIL_ADDRESS_LENGTH_MUST_BE_LESS_THAN_100.toString()
            );
        this.assertArgumentTrue(
                Pattern.matches(
                    "\\w+([-+.']\\w+)*@\\w+([-.]\\w+)*\\.\\w+([-.]\\w+)*",
                    anAddress
                ),
                DefinedErrorCodes.ErrorCodes.EMAIL_ADDRESS_INVALID_FORMAT.toString()
            );

        this.address = anAddress;
    }
}
