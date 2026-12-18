package com.integra.common.infrastrure.service;

import com.integra.common.domain.model.Command;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.http.HttpStatus;
import java.lang.reflect.Method;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.ResponseStatus;

@Aspect
@Component
public class ResponseWrapperAspect {

    @Pointcut("execution(* com.integra.*.ports.adapter.services..*(..))")
    public void controllerMethods() {
    }

    @Around("controllerMethods()")
    public Object wrapResponse(ProceedingJoinPoint joinPoint) throws Throwable {
        Object result = joinPoint.proceed();

        Command command = extractCommand(joinPoint);
        if (command == null) {
            return result;
        }

        HttpStatus httpStatus = extractHttpStatus(joinPoint);
        Map<String, Object> response = createBaseResponseMap(command);
        mergeResultIntoResponse(result, response);

        return ResponseEntity.status(httpStatus).body(response);
    }

    private Command extractCommand(ProceedingJoinPoint joinPoint) {
        for (Object arg : joinPoint.getArgs()) {
            if (arg instanceof Command) {
                return (Command) arg;
            }
        }
        return null;
    }

    private HttpStatus extractHttpStatus(ProceedingJoinPoint joinPoint) {
        HttpStatus httpStatus = HttpStatus.OK;
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        ResponseStatus statusAnnotation = method.getAnnotation(ResponseStatus.class);
        if (statusAnnotation != null) {
            httpStatus = statusAnnotation.code();
        }
        return httpStatus;
    }

    private Map<String, Object> createBaseResponseMap(Command command) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("transactionId", command.transactionId);
        response.put("correlationId", command.correlationId);
        response.put("timeStamp", Instant.now().toString());
        return response;
    }

    private void mergeResultIntoResponse(Object result, Map<String, Object> response) {

        if (result == null) {
            return;
        }

        if (result instanceof ResponseEntity<?>) {
            mergeResultIntoResponse(((ResponseEntity<?>) result).getBody(), response);
            return;
        }

        if (result instanceof Map<?, ?>) {
            Map<?, ?> mapResult = (Map<?, ?>) result;
            for (Map.Entry<?, ?> entry : mapResult.entrySet()) {
                if (entry.getKey() != null) {
                    response.put(entry.getKey().toString(), entry.getValue());
                }
            }
            return;
        }

        if (result instanceof Iterable<?>) {
            response.put("data", result);
            return;
        }

        // Plain DTO or any other object — nest it under "data"
        response.put("data", result);
    }

}
