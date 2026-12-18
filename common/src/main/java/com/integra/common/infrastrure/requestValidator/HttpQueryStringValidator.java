package com.integra.common.infrastrure.requestValidator;

import com.integra.common.AssertionConcern;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Aspect
@Component
@ConditionalOnProperty(
    prefix = "http",
    name = "request.validation.enabled",
    havingValue = "true",
    matchIfMissing = false
)
public class HttpQueryStringValidator extends AssertionConcern {

    @Autowired
    private HttpServletRequest request;

    @Value("${http.queryString.size}")
    private int maxHttpQueryStringLength;

    public void queryStringValidationAdvice(ProceedingJoinPoint joinPoint) {
        Map<String, String[]> parameterMap = request.getParameterMap();

        int totalQueryStringLength = 0;
        for (Map.Entry<String, String[]> entry : parameterMap.entrySet()) {
            for (String value : entry.getValue()) {
                totalQueryStringLength += value.length();
            }
        }

        try {
            if (totalQueryStringLength > maxHttpQueryStringLength) {
                this.assertArgumentFalse(
                        totalQueryStringLength > maxHttpQueryStringLength,
                        "Query parameter values length exceeded."
                    );
            }

            joinPoint.proceed();
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

    @Around("execution(* com.integra.*.ports.adapter.services..*(..))")
    public void w_queryStringValidationAdvice(ProceedingJoinPoint joinPoint) {
        queryStringValidationAdvice(joinPoint);
    }
}
