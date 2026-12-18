package com.integra.common.infrastrure.exception;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.integra.common.domain.model.Command;
import com.integra.common.domain.model.Query;
import com.integra.common.exception.LimitExceededException;
import com.integra.common.notification.ApplicationExceptionNotificationPublisher;
import java.io.NotActiveException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Aspect
@Component
public class GlobalExceptionHandlerService {

    @Autowired
    private ApplicationExceptionNotificationPublisher exceptionNotificationPublisher;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public ApplicationException publishMQListenerExcpetion(
        Exception ex,
        String event,
        String methodSignature
    ) {
        Map<String, String> exceptionOriginMetaData = originMetaData(
            methodSignature
        );

        ApplicationException applicationException = createApplicationException(
            ex,
            event,
            exceptionOriginMetaData
        );
        notifyException(applicationException);
        return applicationException;
    }

    public ApplicationException publishAPIExcpetion(
        Exception ex,
        JoinPoint joinPoint,
        String... args
    ) {
        HttpStatus status = determineHttpStatus(ex);
        Map<String, String> exceptionOriginMetaData = originMetaData(
            joinPoint.getSignature().toString()
        );
        ApplicationException applicationException = createApplicationException(
            ex,
            status,
            exceptionOriginMetaData,
            args
        );
        notifyException(applicationException);
        return applicationException;
    }

    public ApplicationException publishAPIExcpetion(
        Exception ex,
        JoinPoint joinPoint,
        Map<String, Object> args
    ) {
        HttpStatus status = determineHttpStatus(ex);
        Map<String, String> exceptionOriginMetaData = originMetaData(
            joinPoint.getSignature().toString()
        );
        ApplicationException applicationException = createApplicationException(
            ex,
            status,
            exceptionOriginMetaData,
            args
        );
        notifyException(applicationException);
        return applicationException;
    }

    @AfterThrowing(
        pointcut = "execution(* com.integra.*.ports.adapter.services..*(..)) or execution(* com.integra.*.ports.adapter.resources..*(..))",
        throwing = "ex"
    )
    public void handleServiceControllerException(
        JoinPoint joinPoint,
        Exception ex
    ) {
        Object[] requestInput = joinPoint.getArgs();
        ApplicationException applicationException = null;
        if (requestInput.length != 0) {
            if (requestInput[0] instanceof Command) {
                Map<String, Object> map = convertObjectToJson(requestInput[0]);
                applicationException = publishAPIExcpetion(ex, joinPoint, map);
            } else if (requestInput[0] instanceof Query) {
                Map<String, Object> map = convertObjectToJson(requestInput[0]);
                applicationException = publishAPIExcpetion(ex, joinPoint, map);
            } else {
                ArrayList<String> values = getValues(requestInput);
                applicationException = publishAPIExcpetion(
                    ex,
                    joinPoint,
                    values.toArray(new String[0])
                );
            }
        }

        throw new RuntimeException(
            convertExceptionToJsonString(applicationException)
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleException(
        Exception applicationException
    ) {
        ApiErrorResponse apiErrorResponse = parseExceptionFromJson(
            applicationException.getMessage()
        );
        return new ResponseEntity<>(
            apiErrorResponse,
            HttpStatus.valueOf(apiErrorResponse.status)
        );
    }

    private Map<String, Object>  convertObjectToJson(Object object) {
        ObjectMapper objectMapper = new ObjectMapper();
        Map<String, Object> map = null;
        try {
            map = objectMapper.convertValue(object, Map.class);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        return map;
    }

    private ArrayList<String> getValues(Object[] inputObjetcs) {
        ArrayList<String> values = new ArrayList<>();
        try {
            for (Object value : inputObjetcs) {
                values.add(value.toString());
            }
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }

        return values;
    }

    private ApplicationException createApplicationException(
        Exception ex,
        HttpStatus status,
        Map<String, String> exceptionOriginMetaData,
        Map<String, Object> requestBody
    ) {
        String stackTrace = getFirstFiveStackTraceLines(ex);
        return new ApplicationException(
            this.getClass().getName(),
            exceptionOriginMetaData.get("serviceName"),
            exceptionOriginMetaData.get("className"),
            exceptionOriginMetaData.get("methodName"),
            ex.getMessage(),
            status.value(),
            ex.getMessage(),
            ex.getMessage(),
            ex.getMessage(),
            convertObjectToJSONString(requestBody),
            (String) requestBody.get("clientId"),
            (String) requestBody.get("clientRequestId"),
            (String) requestBody.get("correlationId"),
            (String) requestBody.get("transactionId"),
            (String) requestBody.get("clientIpAddress"),
            (String) requestBody.get("latitude"),
            (String) requestBody.get("longitude"),
            stackTrace
        );
    }

    private ApplicationException createApplicationException(
        Exception ex,
        HttpStatus status,
        Map<String, String> exceptionOriginMetaData,
        String... requestBody
    ) {
        String stackTrace = getFirstFiveStackTraceLines(ex);
        return new ApplicationException(
            this.getClass().getName(),
            exceptionOriginMetaData.get("serviceName"),
            exceptionOriginMetaData.get("className"),
            exceptionOriginMetaData.get("methodName"),
            ex.getMessage(),
            status.value(),
            ex.getMessage(),
            ex.getMessage(),
            ex.getMessage(),
            convertVarArgsToString(requestBody),
            "NA",
            "NA",
            "NA",
            "NA",
            "NA",
            "NA",
            "NA",
            stackTrace
        );
    }

    private ApplicationException createApplicationException(
        Exception ex,
        String requestBody,
        Map<String, String> exceptionOriginMetaData
    ) {
        JsonNode jsonObject = converJsonStringToObject(requestBody);
        String stackTrace = getFirstFiveStackTraceLines(ex);
        return new ApplicationException(
            this.getClass().getName(),
            exceptionOriginMetaData.get("serviceName"),
            exceptionOriginMetaData.get("className"),
            exceptionOriginMetaData.get("methodName"),
            ex.getMessage(),
            determineHttpStatus(ex).value(),
            ex.getMessage(),
            ex.getMessage(),
            ex.getMessage(),
            requestBody,
            jsonObject.get("clientId").asText(),
            jsonObject.get("clientRequestId").asText(),
            jsonObject.get("correlationId").asText(),
            jsonObject.get("transactionId").asText(),
            jsonObject.get("clientIpAddress").asText(),
            jsonObject.get("latitude").asText(),
            jsonObject.get("longitude").asText(),
            stackTrace
        );
    }

    private HttpStatus determineHttpStatus(Exception ex) {
        if (
            ex instanceof IllegalArgumentException ||
            ex instanceof IllegalStateException
        ) {
            return HttpStatus.BAD_REQUEST;
        } else if (ex instanceof NoSuchElementException) {
            return HttpStatus.NOT_FOUND;
        } else if (ex instanceof NotActiveException) {
            return HttpStatus.FORBIDDEN;
        } else if (ex instanceof LimitExceededException) {
            return HttpStatus.UNPROCESSABLE_ENTITY;
        } else if (ex instanceof DuplicateKeyException) {
            return HttpStatus.CONFLICT;
        } else {
            return HttpStatus.INTERNAL_SERVER_ERROR;
        }
    }

    private String getFirstFiveStackTraceLines(Throwable throwable) {
        StringBuilder sb = new StringBuilder();
        StackTraceElement[] stackTrace = throwable.getStackTrace();
        int limit = Math.min(5, stackTrace.length);

        for (int i = 0; i < limit; i++) {
            sb.append(stackTrace[i].toString()).append("\n");
        }
        return sb.toString();
    }

    private void notifyException(ApplicationException exception) {
        ApplicationExceptionOccured event = new ApplicationExceptionOccured(
            exception
        );
        exceptionNotificationPublisher.publish(event);
    }

    private String convertExceptionToJsonString(
        ApplicationException exception
    ) {
        try {
            ObjectNode jsonNode = objectMapper.createObjectNode();
            jsonNode.put("transactionId", exception.transactionId());
            jsonNode.put("correlationId", exception.correlationId());
            jsonNode.put("clientId", exception.clientId());  
            jsonNode.put("definedErrorCode", exception.defineErrorCode());
            jsonNode.put("httpStatusCode", exception.httpStatusCode());
            jsonNode.put("errorCode", exception.errorCode());
            jsonNode.put("errorMessage", exception.errorMessage());
            jsonNode.put("debugMessage", exception.debugMessage());
            return jsonNode.toString();
        } catch (Exception ex) {
            return "{}"; 
        }
    }

    private ApiErrorResponse parseExceptionFromJson(String jsonString) {
        try {
            JsonNode jsonNode = objectMapper.readTree(jsonString);
            return new ApiErrorResponse(
                jsonNode.get("transactionId").asText(),
                jsonNode.get("correlationId").asText(),
                jsonNode.get("definedErrorCode").asText(),
                jsonNode.get("httpStatusCode").asInt(),
                jsonNode.get("errorCode").asText(),
                jsonNode.get("errorMessage").asText(),
                jsonNode.get("debugMessage").asText()
            );
        } catch (Exception ex) {
            ex.printStackTrace();
            return new ApiErrorResponse(
                "NA",
                "NA",
                "NA",
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "NA",
                "NA",
                ex.getMessage()
            );
        }
    }

    private String convertObjectToJSONString(Object obj) {
        ObjectMapper objectMapper = new ObjectMapper();

        String jsonString = null;
        try {
            jsonString = objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }

        return jsonString;
    }

    private static String convertVarArgsToString(String... requestBody) {
        // Join the strings with a delimiter (e.g., a space, comma, or nothing)
        return String.join(":", requestBody); // Using space as a delimiter
    }

    private Map<String, String> originMetaData(String methodSignature) {
        Map<String, String> map = new HashMap<String, String>();
        ArrayList<String> signatureParts = new ArrayList<>();
        for (String part : methodSignature.split("\\.")) {
            signatureParts.add(part);
        }
        map.put("serviceName", signatureParts.get(2));
        map.put("className", signatureParts.get(signatureParts.size() - 2));
        map.put("methodName", signatureParts.get(signatureParts.size() - 1));
        return map;
    }

    private JsonNode converJsonStringToObject(String jsonString) {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            return objectMapper.readTree(jsonString);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
        return null;
    }
}
