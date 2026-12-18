package com.integra.customermgmt.domain.model.DomainConfiguration;

import com.integra.common.domain.model.ValueObject;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;
import lombok.ToString;

@ToString
public class KycConfiguration extends ValueObject {

    private Boolean kycEnabled;
    private Boolean minimalKycEnabled;
    private Boolean fullKycEnabled;

    public KycConfiguration(
        Boolean kycEnabled,
        Boolean minimalKycEnabled,
        Boolean fullKycEnabled
    ) {
        super();
        this.setMinimalKycEnabled(minimalKycEnabled);
        this.setFullKycEnabled(fullKycEnabled);
        this.setKycEnabled(kycEnabled, minimalKycEnabled, fullKycEnabled);
    }

    public Boolean kycEnabled() {
        return kycEnabled;
    }

    public Boolean minimalKycEnabled() {
        return minimalKycEnabled;
    }

    public Boolean fullKycEnabled() {
        return fullKycEnabled;
    }

    private void setKycEnabled(
        Boolean kycEnabled,
        Boolean minimalKycEnabled,
        Boolean fullKycEnabled
    ) {
        this.assertArgumentNotNull(
                kycEnabled,
                DefinedErrorCodes.ErrorCodes.KYC_ENABLED_FLAG_REQUIRED.toString()
            );

        if (!kycEnabled) {
            assertStateFalse(
                minimalKycEnabled,
                DefinedErrorCodes.ErrorCodes.MINIMAL_KYC_SHOULD_BE_DISABLED.toString()
            );
            assertStateFalse(
                fullKycEnabled,
                DefinedErrorCodes.ErrorCodes.FULL_KYC_SHOULD_BE_DISABLED.toString()
            );
        } else {
            assertStateTrue(
                minimalKycEnabled == true || fullKycEnabled == true,
                DefinedErrorCodes.ErrorCodes.MINIMAL_OR_FULL_KYC_SHOULD_BE_ENABLED.toString()
            );
        }
        this.kycEnabled = kycEnabled;
    }

    private void setMinimalKycEnabled(Boolean minimalKycEnabled) {
        this.assertArgumentNotNull(
                minimalKycEnabled,
                DefinedErrorCodes.ErrorCodes.MINIMAL_KYC_ENABLED_FLAG_REQUIRED.toString()
            );
        this.minimalKycEnabled = minimalKycEnabled;
    }

    private void setFullKycEnabled(Boolean fullKycEnabled) {
        this.assertArgumentNotNull(
                fullKycEnabled,
                DefinedErrorCodes.ErrorCodes.FULL_KYC_ENABLED_FLAG_REQUIRED.toString()
            );
        this.fullKycEnabled = fullKycEnabled;
    }

    public Boolean isKycEnabled() {
        return this.kycEnabled;
    }

    public Boolean isMinimalKycEnabled() {
        return this.minimalKycEnabled;
    }

    public Boolean isFullKycEnabled() {
        return this.fullKycEnabled;
    }
}
