package com.integra.common;

import com.integra.common.exception.LimitExceededException;
import com.integra.common.exception.NotActiveException;
import java.util.NoSuchElementException;
import org.springframework.dao.DuplicateKeyException;

public class AssertionConcern {

    protected AssertionConcern() {
        super();
    }
    
    protected void assertArgumentEquals(
        Object anObject1,
        Object anObject2,
        String aMessage
    ) {
        if (!anObject1.equals(anObject2)) {
            aMessage = String.format("%s", aMessage);
            throw new IllegalArgumentException(aMessage);
        }
    }

    protected void assertArgumentFalse(boolean aBoolean, String aMessage) {
        if (aBoolean) {
            aMessage = String.format("%s", aMessage);
            throw new IllegalArgumentException(aMessage);
        }
    }

    protected void assertArgumentLength(
        String aString,
        int aMaximum,
        String aMessage
    ) {
        int length = aString.trim().length();
        if (length > aMaximum) {
            aMessage = String.format("%s", aMessage);
            throw new IllegalArgumentException(aMessage);
        }
    }

    protected void assertArgumentLength(
        String aString,
        int aMinimum,
        int aMaximum,
        String aMessage
    ) {
        int length = aString.trim().length();
        aMessage = String.format("%s", aMessage);
        if (length < aMinimum || length > aMaximum) {
            throw new IllegalArgumentException(aMessage);
        }
    }

    protected void assertArgumentNotEmpty(String aString, String aMessage) {
        if (aString == null || aString.trim().isEmpty()) {
            aMessage = String.format("%s", aMessage);
            throw new IllegalArgumentException(aMessage);
        }
    }

    protected void assertArgumentNotEquals(
        Object anObject1,
        Object anObject2,
        String aMessage
    ) {
        if (anObject1.equals(anObject2)) {
            aMessage = String.format("%s", aMessage);
            throw new IllegalArgumentException(aMessage);
        }
    }

    protected void assertArgumentNotNull(Object anObject, String aMessage) {
        if (anObject == null) {
            aMessage = String.format("%s", aMessage);
            throw new IllegalArgumentException(aMessage);
        }
    }

    protected void assertArgumentRange(
        double aValue,
        double aMinimum,
        double aMaximum,
        String aMessage
    ) {
        if (aValue < aMinimum || aValue > aMaximum) {
            aMessage = String.format("%s", aMessage);
            throw new IllegalArgumentException(aMessage);
        }
    }

    protected void assertArgumentRange(
        float aValue,
        float aMinimum,
        float aMaximum,
        String aMessage
    ) {
        if (aValue < aMinimum || aValue > aMaximum) {
            aMessage = String.format("%s", aMessage);
            throw new IllegalArgumentException(aMessage);
        }
    }

    protected void assertArgumentRange(
        int aValue,
        int aMinimum,
        int aMaximum,
        String aMessage
    ) {
        if (aValue < aMinimum || aValue > aMaximum) {
            aMessage = String.format("%s", aMessage);
            throw new IllegalArgumentException(aMessage);
        }
    }

    protected void assertArgumentRange(
        long aValue,
        long aMinimum,
        long aMaximum,
        String aMessage
    ) {
        if (aValue < aMinimum || aValue > aMaximum) {
            aMessage = String.format("%s", aMessage);
            throw new IllegalArgumentException(aMessage);
        }
    }

    protected void assertArgumentTrue(boolean aBoolean, String aMessage) {
        if (!aBoolean) {
            aMessage = String.format("%s", aMessage);
            throw new IllegalArgumentException(aMessage);
        }
    }

    protected void assertStateFalse(boolean aBoolean, String aMessage) {
        if (aBoolean) {
            aMessage = String.format("%s", aMessage);
            throw new IllegalStateException(aMessage);
        }
    }

    protected void assertStateTrue(boolean aBoolean, String aMessage) {
        if (!aBoolean) {
            aMessage = String.format("%s", aMessage);
            throw new IllegalStateException(aMessage);
        }
    }

    protected void assertElementExists(
        boolean anElementExists,
        String aMessage
    ) {
        if (!anElementExists) {
            aMessage = String.format("%s", aMessage);
            throw new NoSuchElementException(aMessage);
        }
    }

    protected void assertElementNotExists(
        boolean anElementExists,
        String aMessage
    ) {
        if (anElementExists) {
            aMessage = String.format("%s", aMessage);
            throw new DuplicateKeyException(aMessage);
        }
    }

    protected void assertLimitNotExceed(
        Double value,
        Double limit,
        String aMessage
    ) {
        if (value > limit) {
            aMessage = String.format("%s", aMessage);
            throw new LimitExceededException(aMessage);
        }
    }

    protected void assertUpperLimitNotExceed(
        Double value,
        Double limit,
        String aMessage
    ) {
        if (value > limit) {
            aMessage = String.format("%s", aMessage);
            throw new LimitExceededException(aMessage);
        }
    }

    protected void assertLowerLimitNotExceed(
        Double value,
        Double limit,
        String aMessage
    ) {
        if (value < limit) {
            aMessage = String.format("%s", aMessage);
            throw new LimitExceededException(aMessage);
        }
    }

    protected void assertAgrumentNumeric(String str, String aMessage) {
        try {
            Double.parseDouble(str);
        } catch (NumberFormatException e) {
            aMessage = String.format("%s", aMessage);
            throw new IllegalArgumentException(aMessage);
        }
    }

    protected void assertActive(Boolean state, String aMessage) {
        if (!state) {
            aMessage = String.format("%s", aMessage);
            throw new NotActiveException(aMessage);
        }
    }
    
	protected void assertTransferLimitNotExceed(int value, int limit, String aMessage) {
		if (value > limit) {
			aMessage = String.format("%s", aMessage);
			throw new LimitExceededException(aMessage);
		}
	}

	protected void assertTransferAmountLimitNotExceed(Double value, Double limit, String aMessage) {
		if (value > limit) {
			aMessage = String.format("%s", aMessage);
			throw new LimitExceededException(aMessage);
		}
	}
}