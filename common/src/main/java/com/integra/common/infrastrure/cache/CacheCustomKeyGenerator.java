package com.integra.common.infrastrure.cache;

import java.lang.reflect.Method;
import java.util.Arrays;
import org.springframework.cache.interceptor.KeyGenerator;
import org.springframework.stereotype.Component;

@Component("cacheCustomKeyGenerator")
public class CacheCustomKeyGenerator implements KeyGenerator {

    @Override
    public Object generate(Object target, Method method, Object... params) {
        return Arrays.toString(params);
    }

    public Object generate(Object... params) {
        return Arrays.toString(params);
    }
}
