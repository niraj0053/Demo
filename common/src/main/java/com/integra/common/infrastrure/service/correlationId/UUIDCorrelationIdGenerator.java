package com.integra.common.infrastrure.service.correlationId;

import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
class UUIDCorrelationIdGenerator implements CorrelationIdGenerator {

    @Override
    public String generateCorrelationId() {
        return UUID.randomUUID().toString();
    }
}
