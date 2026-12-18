package com.integra.common.infrastrure.logging;

import java.util.Arrays;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect
@Component
public class ApplicationLogging {

    @Value("${application.logging.function.trace.enable:false}")
    private boolean isLoggingEnabled;

    @Value("${application.logging.function.arg.trace.enable:false}")
    private boolean isLoggingArgs;

    @Before("execution(* com.integra.*..*.*(..))")
    public void logThreadPackageClass(JoinPoint joinPoint) {
        if (isLoggingEnabled) {
            long threadId = Thread.currentThread().getId();
            String packageName = joinPoint
                .getSignature()
                .getDeclaringTypeName();
            String className = joinPoint
                .getSourceLocation()
                .getWithinType()
                .getSimpleName();
            String methodName = joinPoint.getSignature().getName();
            String logMessage = String.format(
                "{\"logs.type\" : \"function.trace\", \"thread.id\" : %d, \"package.name\" : \"%s\", \"class.name\" : \"%s\", \"method.name\" : \"%s\"",
                threadId,
                packageName,
                className,
                methodName
            );
            if (isLoggingArgs) {
                String argsString = Arrays.stream(joinPoint.getArgs())
                    .map(arg -> arg == null ? "null" : arg.toString())
                    .reduce((arg1, arg2) -> arg1 + ", " + arg2)
                    .orElse("");
                logMessage += String.format(", \"args\" : [%s]", argsString);
            }
            logMessage += "}";
            log.info(logMessage);
        }
    }
}
