package com.integra.common.infrastrure.service.transactionId;

import org.springframework.stereotype.Service;

@Service
public interface TransactionIdGenerator {
    public String generateId();
}
