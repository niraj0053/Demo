package com.integra.customermgmt.domain.model;

import com.integra.common.domain.model.AbstractId;

/**
 * ProgramManagerId
 */
public class BrokerId extends AbstractId {

    protected BrokerId() {
        super();
    }

    public BrokerId(String anId) {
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
        // method to be implemented
    }
}
