package com.integra.customermgmt.domain.model.DomainConfiguration;

import com.integra.common.domain.model.AbstractId;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;

public class DomainConfigurationId extends AbstractId {

    protected DomainConfigurationId() {
        super();
    }

    public DomainConfigurationId(String anId) {
        super(anId);
    }

    @Override
    protected int hashOddValue() {
        return 83811;
    }

    @Override
    protected int hashPrimeValue() {
        return 263;
    }

    @Override
    protected void validateId(String anId) {
        this.assertArgumentNotEmpty(
                anId,
                DefinedErrorCodes.ErrorCodes.DOMAIN_CONFIGURATION_ID_REQUIRED.toString()
            );
    }
}
