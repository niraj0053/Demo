package com.integra.common.infrastrure.requestValidator;

import com.integra.common.AssertionConcern;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Enumeration;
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
public class HttpHeaderValidator extends AssertionConcern {

    @Autowired
    private HttpServletRequest request;

    @Value("${http.header.size}")
    private int maxHttpHeaderLength;

    public void HttpHeaderAdvice(ProceedingJoinPoint joinPoint) {
        Enumeration<String> headerNames = request.getHeaderNames();
        int totalHeaderLength = 0;
        while (headerNames.hasMoreElements()) {
            String headerName = headerNames.nextElement();
            String headerValue = request.getHeader(headerName);

            if (headerValue != null) {
                totalHeaderLength += headerValue.length();
            }
        }

        try {
            if (totalHeaderLength > maxHttpHeaderLength) {
                this.assertArgumentFalse(
                        totalHeaderLength > maxHttpHeaderLength,
                        "Header length is greater than the allowed length."
                    );
            }
            joinPoint.proceed();
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

    @Around("execution(* com.integra.*.ports.adapter.services..*(..))")
    public void w_HttpHeaderAdvice(ProceedingJoinPoint joinPoint) {
        HttpHeaderAdvice(joinPoint);
    }
}
