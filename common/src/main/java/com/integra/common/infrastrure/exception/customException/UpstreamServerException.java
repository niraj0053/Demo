package com.integra.common.infrastrure.exception.customException;

public class UpstreamServerException extends RuntimeException {
    public UpstreamServerException(String message) {
        super(message);
    }
}
