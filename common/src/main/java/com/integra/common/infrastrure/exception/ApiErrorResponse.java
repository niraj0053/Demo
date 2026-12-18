package com.integra.common.infrastrure.exception;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;
import lombok.ToString;

@ToString
public class ApiErrorResponse {

    @JsonFormat(
        shape = JsonFormat.Shape.STRING,
        pattern = "dd-MM-yyyy hh:mm:ss"
    )
    public LocalDateTime timestamp;

    public String transactionId;
    public String correlationId;
    public String definedErrorCode;
    public int status;
    public String errorCode;
    public String errorMessage;
    public String debugMessage;

    public ApiErrorResponse(
        String transactionId,
        String correlationId,
        String definedErrorCode,
        int status,
        String errorCode,
        String errorMessage,
        String debugMessage
    ) {
        this.timestamp = LocalDateTime.now();
        this.transactionId = transactionId;
        this.correlationId = correlationId;
        this.definedErrorCode = definedErrorCode;
        this.status = status;
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.debugMessage = debugMessage;
    }
}
