package com.integra.customermgmt.domain.model.KYC;

import com.integra.common.domain.model.ValueObject;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;

/**
 * OVD
 */
public class OfficallyValidDocument extends ValueObject {

    private String ovdId;
    private String ovdType;
    private String ovdValue;

    protected OfficallyValidDocument() {
        super();
    }

    public OfficallyValidDocument(
        String anOvdType,
        String anOvdId,
        String anOvdValue
    ) {
        super();
        this.setOvdType(anOvdType);
        this.setOvdId(anOvdId);
        this.setOvdValue(anOvdValue);
    }

    public String ovdId() {
        return this.ovdId;
    }

    public String ovdType() {
        return this.ovdType;
    }

    public String ovdValue() {
        return this.ovdValue;
    }

    private void setOvdType(String anOvdType) {
        this.assertArgumentNotEmpty(
                anOvdType,
                DefinedErrorCodes.ErrorCodes.OFFICALLY_VALID_DOCUMENT_TYPE_REQUIRED.toString()
            );
        this.ovdType = anOvdType;
    }

    private void setOvdId(String anOvdId) {
        this.assertArgumentNotEmpty(
                anOvdId,
                DefinedErrorCodes.ErrorCodes.OFFICALLY_VALID_DOCUMENT_ID_REQUIRED.toString()
            );
        this.ovdId = anOvdId;
    }

    private void setOvdValue(String anOvdValue) {
        this.assertArgumentNotEmpty(
                anOvdValue,
                DefinedErrorCodes.ErrorCodes.OFFICALLY_VALID_DOCUMENT_VALUE_REQUIRED.toString()
            );
        this.ovdValue = anOvdValue;
    }

    @Override
    public boolean equals(Object anObject) {
        boolean equalObjects = false;

        if (anObject != null && this.getClass() == anObject.getClass()) {
            OfficallyValidDocument typedObject =
                (OfficallyValidDocument) anObject;
            equalObjects =
                this.ovdType().equals(typedObject.ovdType()) &&
                this.ovdId().equals(typedObject.ovdId()) &&
                this.ovdValue().equals(typedObject.ovdValue());
        }

        return equalObjects;
    }

    @Override
    public int hashCode() {
        int hashCodeValue =
            +(17861 * 179) +
            this.ovdType().hashCode() +
            this.ovdId().hashCode() +
            this.ovdValue().hashCode();

        return hashCodeValue;
    }

    @Override
    public String toString() {
        return (
            "OfficallyValidDocument [ovdType=" +
            ovdType +
            " ovdId=" +
            ovdId +
            " ovdValue=" +
            ovdValue +
            "]"
        );
    }
}
