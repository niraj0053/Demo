package com.integra.customermgmt.domain.model.KYC.Person;

import com.integra.common.domain.model.ValueObject;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;
import lombok.ToString;

@ToString
public final class FullName extends ValueObject {

    private String firstName;
    private String lastName;

    public FullName(String aFirstName, String aLastName) {
        super();
        this.setFirstName(aFirstName);
        this.setLastName(aLastName);
    }

    public String asFormattedName() {
        return this.firstName() + " " + this.lastName();
    }

    public String firstName() {
        return this.firstName;
    }

    public String lastName() {
        return this.lastName;
    }

    public FullName editFullName(String aFirstName, String aLastName) {
        return new FullName(aFirstName, aLastName);
    }

    @Override
    public boolean equals(Object anObject) {
        boolean equalObjects = false;

        if (anObject != null && this.getClass() == anObject.getClass()) {
            FullName typedObject = (FullName) anObject;
            equalObjects =
                this.firstName().equals(typedObject.firstName()) &&
                this.lastName().equals(typedObject.lastName());
        }

        return equalObjects;
    }

    @Override
    public int hashCode() {
        int hashCodeValue =
            +(59151 * 191) +
            this.firstName().hashCode() +
            this.lastName().hashCode();

        return hashCodeValue;
    }

    @Override
    public String toString() {
        return (
            "FullName [firstName=" + firstName + ", lastName=" + lastName + "]"
        );
    }

    protected FullName() {
        super();
    }

    private void setFirstName(String aFirstName) {
        this.assertArgumentNotEmpty(
                aFirstName,
                DefinedErrorCodes.ErrorCodes.FIRST_NAME_REQUIRED.toString()
            );
        this.assertArgumentLength(
                aFirstName,
                1,
                50,
                DefinedErrorCodes.ErrorCodes.FIRST_NAME_LENGTH_SHOULD_BE_GREATER_THAN_1_OR_LESS_THAN_50.toString()
            );

        this.firstName = aFirstName;
    }

    private void setLastName(String aLastName) {
    if (aLastName == null || aLastName.trim().isEmpty()) {
        this.lastName = null;
        return;
    }

    this.assertArgumentLength(
        aLastName,
        1,
        50,
        DefinedErrorCodes.ErrorCodes.LAST_NAME_LENGTH_SHOULD_BE_GREATER_THAN_1_OR_LESS_THAN_50.toString()
    );
    
    this.lastName = aLastName;
}

}
