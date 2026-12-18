package com.integra.common.infrastrure.requestValidator;

import com.integra.common.AssertionConcern;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

@Aspect
@Component
@ConditionalOnProperty(
    prefix = "http",
    name = "request.validation.enabled",
    havingValue = "true",
    matchIfMissing = false
)
public class HttpPayloadValidator extends AssertionConcern {

    @Autowired
    private HttpServletRequest request;

    @Value("${http.payload.size}")
    private int maxHttpPayloadLength;

    private boolean methodWithBody(String method) {
        if (method == null) {
            return false;
        }
        String m = method.toUpperCase();
        return "POST".equals(m) || "PUT".equals(m) || "PATCH".equals(m);
    }

    private boolean isMultipart(String contentType) {
        return contentType != null && contentType.toLowerCase().startsWith(MediaType.MULTIPART_FORM_DATA_VALUE);
    }

    private boolean isJson(String contentType) {
        return contentType != null && contentType.toLowerCase().startsWith(MediaType.APPLICATION_JSON_VALUE);
    }

    public Object httpPayloadLengthAdvice(ProceedingJoinPoint joinPoint) {
        try {
            String contentType = request.getContentType();
            String method = request.getMethod();

            if (!methodWithBody(method)) {
                return joinPoint.proceed();
            }

            // Skip validation for multipart or non-JSON requests (avoid consuming request stream)
            if (isMultipart(contentType) || !isJson(contentType)) {
                return joinPoint.proceed();
            }

            long contentLength = request.getContentLengthLong();
            if (contentLength > 0 && contentLength > maxHttpPayloadLength) {
                this.assertArgumentFalse(
                    true,
                    "Payload values length exceeded."
                );
            }

            return joinPoint.proceed();
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

    @Around("execution(* com.integra.*.ports.adapter.services..*(..))")
    public Object w_httpPayloadLengthAdvice(ProceedingJoinPoint joinPoint) {
        return httpPayloadLengthAdvice(joinPoint);
    }
}
