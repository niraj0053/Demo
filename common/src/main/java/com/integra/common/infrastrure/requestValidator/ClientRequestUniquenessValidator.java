package com.integra.common.infrastrure.requestValidator;

import com.integra.common.AssertionConcern;
import com.integra.common.domain.model.Command;
import com.integra.common.domain.model.Query;
import com.integra.common.exception.DefinedErrorCodes;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

@Aspect
@Component
@ConditionalOnProperty(
        name = "client-request-uniqueness-validator.enabled",
        havingValue = "true",
        matchIfMissing = false
)
@RequiredArgsConstructor
public class ClientRequestUniquenessValidator extends AssertionConcern {

    @Value("${client-request-uniqueness-validator.cache.name:clientRequestIdCache}")
    private String cacheName;

    @Value("${client-request-uniqueness-validator.cache.ttlDays:30}")
    private long ttlDays;

    private final CacheManager cacheManager;

    @Around("@annotation(com.integra.common.infrastrure.annotation.ClientRequestUniquenessValidation)")
    public Object validateClientRequestId(ProceedingJoinPoint joinPoint) throws Throwable {
        String clientRequestId = extractAndAssignClientRequestId(joinPoint.getArgs());
        validateClientRequestIdNotBlankOrNA(clientRequestId);

        String cacheKey = buildCacheKey(joinPoint, clientRequestId);

        Cache cache = getCache();
        if (cache == null) {
            return joinPoint.proceed();
        }

        handleCachedRequestId(cache, cacheKey);

        return proceedAndCacheRequestId(joinPoint, cache, cacheKey);
    }

    private void validateClientRequestIdNotBlankOrNA(String clientRequestId) {
        this.assertArgumentFalse(
                isBlank(clientRequestId) || "NA".equalsIgnoreCase(clientRequestId),
                DefinedErrorCodes.ErrorCodes.CLIENT_REQUEST_ID_MISSING.toString()
        );
    }

    private void validateRequestIdNotDuplicate(boolean isDuplicate) {
        this.assertElementNotExists(
                isDuplicate,
                DefinedErrorCodes.ErrorCodes.CLIENT_REQUEST_ID_ALREADY_EXISTS.toString()
        );
    }

    private Cache getCache() {
        return cacheManager.getCache(Objects.requireNonNull(cacheName));
    }

    private String buildCacheKey(ProceedingJoinPoint joinPoint, String clientRequestId) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String methodName = signature.getMethod().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();

        return String.join(":",
                defaultIfBlank(className),
                defaultIfBlank(methodName),
                defaultIfBlank(clientRequestId)
        );
    }

    private String defaultIfBlank(String value) {
        return isBlank(value) ? "NA" : value.trim();
    }

    private void handleCachedRequestId(Cache cache, String cacheKey) {
        Cache.ValueWrapper existing = cache.get(cacheKey);
        if (existing != null) {
            processExistingCacheEntry(cache, cacheKey, existing);
        }
    }

    private void processExistingCacheEntry(Cache cache, String cacheKey, Cache.ValueWrapper existing) {
        Object value = existing.get();
        long now = System.currentTimeMillis();

        if (!isExpired(value, now)) {
            validateRequestIdNotDuplicate(true);
            return;
        }

        evictExpiredEntry(cache, cacheKey);
    }

    private void evictExpiredEntry(Cache cache, String cacheKey) {
        cache.evict(cacheKey);
    }

    private Object proceedAndCacheRequestId(
            ProceedingJoinPoint joinPoint,
            Cache cache,
            String cacheKey
    ) throws Throwable {

        Object result = null;
        Throwable error = null;

        try {
            result = joinPoint.proceed();
        } catch (Throwable t) {
            error = t;
        }

        // Always cache request id regardless of transaction outcome
        cacheRequestIdWithTimestamp(cache, cacheKey);

        if (error != null) {
            throw error;
        }

        return result;
    }

    private void cacheRequestIdWithTimestamp(Cache cache, String cacheKey) {
        long expirationTime = System.currentTimeMillis() + ttlMillis();
        cache.put(cacheKey, expirationTime);
    }

    private String extractAndAssignClientRequestId(Object[] args) {
        if (args == null) {
            return extractClientRequestId(args);
        }

        for (Object arg : args) {
            if (arg instanceof Command) {
                return extractAndAssignFromCommand((Command) arg, args);
            }

            if (arg instanceof Query) {
                return extractAndAssignFromQuery((Query) arg, args);
            }
        }

        return extractClientRequestId(args);
    }

    private String extractAndAssignFromCommand(Command command, Object[] args) {
        if (isValidClientRequestId(command.clientRequestId)) {
            return command.clientRequestId;
        }

        String resolved = extractClientRequestId(args);
        if (!isBlank(resolved)) {
            command.clientRequestId = resolved;
            return resolved;
        }

        return resolved;
    }

    private String extractAndAssignFromQuery(Query query, Object[] args) {
        if (isValidClientRequestId(query.clientRequestId)) {
            return query.clientRequestId;
        }

        String resolved = extractClientRequestId(args);
        if (!isBlank(resolved)) {
            query.clientRequestId = resolved;
            return resolved;
        }

        return resolved;
    }

    private boolean isValidClientRequestId(String clientRequestId) {
        return !isBlank(clientRequestId) && !"NA".equalsIgnoreCase(clientRequestId);
    }

    private String extractClientRequestId(Object[] args) {
        String idFromArgs = extractClientRequestIdFromArgs(args);
        if (idFromArgs != null) {
            return idFromArgs;
        }

        return extractClientRequestIdFromHttpRequest();
    }

    private String extractClientRequestIdFromArgs(Object[] args) {
        if (args == null) {
            return null;
        }

        for (Object arg : args) {
            String id = tryFromGetterThenField(arg);
            if (isValidClientRequestId(id)) {
                return id;
            }
        }

        return null;
    }

    private String extractClientRequestIdFromHttpRequest() {
        HttpServletRequest request = currentRequest();
        return request != null ? request.getParameter("clientRequestId") : null;
    }

    private String tryFromGetterThenField(Object arg) {
        if (arg == null) {
            return null;
        }

        String idFromGetter = tryExtractFromGetter(arg);
        if (idFromGetter != null) {
            return idFromGetter;
        }

        return tryExtractFromField(arg);
    }

    private String tryExtractFromGetter(Object arg) {
        try {
            Method m = arg.getClass().getMethod("getClientRequestId");
            Object v = m.invoke(arg);
            return v != null ? v.toString() : null;
        } catch (Exception ignored) {
            return null;
        }
    }

    private String tryExtractFromField(Object arg) {
        try {
            Field f = arg.getClass().getDeclaredField("clientRequestId");
            f.setAccessible(true);
            Object v = f.get(arg);
            return v != null ? v.toString() : null;
        } catch (Exception ignored) {
            return null;
        }
    }

    private HttpServletRequest currentRequest() {
        try {
            ServletRequestAttributes attributes =
                    (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
            return attributes.getRequest();
        } catch (Exception ignored) {
            return null;
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private long ttlMillis() {
        return TimeUnit.DAYS.toMillis(ttlDays);
    }

    private boolean isExpired(Object value, long now) {
        return value instanceof Long && now >= (Long) value;
    }
}