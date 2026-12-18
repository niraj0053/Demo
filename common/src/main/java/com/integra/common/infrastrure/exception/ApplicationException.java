package com.integra.common.infrastrure.exception;

import com.integra.common.application.ReslutWithApplicationExceptionEvent;
import com.integra.common.domain.model.Entity;
import lombok.ToString;

@ToString
public class ApplicationException extends Entity {

    private String boundedContext;
    private String serviceName;
    private String methodName;
    private String className;
    private String definedErrorCode;
    private int httpStatusCode;
    private String errorCode;
    private String errorMessage;
    private String debugMessage;
    private String requestPayload;
    private String clientId;
    private String correlationId;
    private String transactionId;
    private String clientIpAddress;
    private String latitude;
    private String longitude;
    private String stackTrace;
    private String clientRequestId;

    protected ApplicationException(
        String boundedContext,
        String serviceName,
        String className,
        String methodName,
        String definedErrorCode,
        int httpStatusCode,
        String errorCode,
        String errorMessage,
        String debugMessage,
        String requestPayload,
        String clientId,
        String clientRequestId,
        String correlationId,
        String transactionId,
        String clientIpAddress,
        String latitude,
        String longitude,
        String stackTrace
    ) {
        super();
        this.setBoundedContext(boundedContext);
        this.setServiceName(serviceName);
        this.setClassName(className);
        this.setMethodName(methodName);
        this.setDefinedErrorCode(definedErrorCode);
        this.setHttpStatusCode(httpStatusCode);
        this.setErrorCode(errorCode);
        this.setErrorMessage(errorMessage);
        this.setDebugMessage(debugMessage);
        this.setRequestPayload(requestPayload);
        this.setClientId(clientId);
        this.setClientRequestId(clientRequestId);
        this.setCorrelationId(correlationId);
        this.setTransactionId(transactionId);
        this.setClientIpAddress(clientIpAddress);
        this.setLatitude(latitude);
        this.setLongitude(longitude);
        this.setStackTrace(stackTrace);
    }

    protected ApplicationException(
        String boundedContext,
        String definedErrorCode,
        int httpStatusCode,
        String errorCode,
        String errorMessage,
        String debugMessage
    ) {
        super();
        this.setBoundedContext(boundedContext);
        this.setDefinedErrorCode(definedErrorCode);
        this.setHttpStatusCode(httpStatusCode);
        this.setErrorCode(errorCode);
        this.setErrorMessage(errorMessage);
        this.setDebugMessage(debugMessage);
    }

    public static ApplicationException add(
        String boundedContext,
        String definedErrorCode,
        int httpStatusCode,
        String errorCode,
        String errorMessage,
        String debugMessage
    ) {
        ApplicationException applicationException = new ApplicationException(
            boundedContext,
            definedErrorCode,
            httpStatusCode,
            errorCode,
            errorMessage,
            debugMessage
        );
        return applicationException;
    }

    public ReslutWithApplicationExceptionEvent<
        ApplicationException,
        ApplicationExceptionChanged
    > change(
        String boundedContext,
        String definedErrorCode,
        int httpStatusCode,
        String errorCode,
        String errorMessage,
        String debugMessage
    ) {
        ApplicationException applicationException = new ApplicationException(
            boundedContext,
            definedErrorCode,
            httpStatusCode,
            errorCode,
            errorMessage,
            debugMessage
        );
        ApplicationExceptionChanged event = new ApplicationExceptionChanged(
            applicationException
        );
        return new ReslutWithApplicationExceptionEvent<
            ApplicationException,
            ApplicationExceptionChanged
        >(applicationException, event);
    }

    public String boundedContext() {
        return this.boundedContext;
    }

    public String serviceName() {
        return this.serviceName;
    }

    public String methodName() {
        return this.methodName;
    }

    public String className() {
        return this.className;
    }

    public String requestPayload() {
        return this.requestPayload;
    }

    public String defineErrorCode() {
        return this.definedErrorCode;
    }

    public int httpStatusCode() {
        return this.httpStatusCode;
    }

    public String errorCode() {
        return this.errorCode;
    }

    public String errorMessage() {
        return this.errorMessage;
    }

    public String debugMessage() {
        return this.debugMessage;
    }

    public String stackTrace() {
        return this.stackTrace;
    }

    public String correlationId() {
        return this.correlationId;
    }

    public String transactionId() {
        return this.transactionId;
    }

    public String clientIpAddress() {
        return this.clientIpAddress;
    }

    public String latitude() {
        return this.latitude;
    }

    public String longitude() {
        return this.longitude;
    }

    public String clientId() {
        return this.clientId;
    }

    public String clientRequestId() {
        return this.clientRequestId;
    }

    private void setClientId(String clientId) {
        this.clientId = clientId;
    }

    private void setClientRequestId(String clientRequestId) {
        this.clientRequestId = clientRequestId;
    }

    private void setDefinedErrorCode(String definedErrorCode) {
        this.assertArgumentNotEmpty(
                definedErrorCode,
                "Defined error code is required."
            );
        this.definedErrorCode = definedErrorCode;
    }

    private void setHttpStatusCode(int httpStatusCode) {
        this.assertArgumentRange(
                httpStatusCode,
                100,
                600,
                "Please provide http status code within range [100 - 600]."
            );
        this.httpStatusCode = httpStatusCode;
    }

    private void setErrorCode(String errorCode) {
        this.assertArgumentNotEmpty(errorCode, "The error code is required.");
        this.errorCode = errorCode;
    }

    private void setErrorMessage(String errorMessage) {
        this.assertArgumentNotEmpty(
                errorMessage,
                "The error message is required."
            );
        this.errorMessage = errorMessage;
    }

    private void setDebugMessage(String debugMessage) {
        this.assertArgumentNotEmpty(
                debugMessage,
                "The debug message is required."
            );
        this.debugMessage = debugMessage;
    }

    private void setBoundedContext(String boundedContext) {
        this.assertArgumentNotEmpty(
                boundedContext,
                "The bounded context is required"
            );
        this.boundedContext = boundedContext;
    }

    private void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    private void setMethodName(String methodName) {
        this.methodName = methodName;
    }

    private void setClassName(String className) {
        this.className = className;
    }

    private void setRequestPayload(String requestPayload) {
        this.requestPayload = requestPayload;
    }

    private void setCorrelationId(String correlationId) {
        this.correlationId = correlationId;
    }

    private void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    private void setClientIpAddress(String clientIpAddress) {
        this.clientIpAddress = clientIpAddress;
    }

    private void setLatitude(String latitude) {
        this.latitude = latitude;
    }

    private void setLongitude(String longitude) {
        this.longitude = longitude;
    }

    private void setStackTrace(String stackTrace) {
        this.assertArgumentNotEmpty(stackTrace, "The stack trace is required.");
        this.stackTrace = stackTrace;
    }
}
