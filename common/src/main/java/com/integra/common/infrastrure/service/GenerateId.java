package com.integra.common.infrastrure.service;

import com.integra.common.domain.model.Command;
import com.integra.common.domain.model.Query;
import com.integra.common.infrastrure.service.correlationId.CorrelationIdGenerator;
import com.integra.common.infrastrure.service.transactionId.TransactionIdGenerator;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class GenerateId {

    @Autowired
    private TransactionIdGenerator transactionIdGenerator;

    @Autowired
    private CorrelationIdGenerator correlationIdGenerator;

    @Pointcut(value = "execution(* com.integra.programMngrMgmt.application..*(..))")
    public void generateIdProgrammngrPointcut() {
    }

    @Pointcut(value = "execution(* com.integra.walletmgmt.application..*(..))")
    public void generateIdWalletmgmtPointcut() {
    }

    @Pointcut(value = "execution(* com.integra.walletcompliance.application..*(..))")
    public void generateIdWalletCompliancePointcut() {
    }

    @Pointcut(value = "execution(* com.integra.walletTransfer.application..*(..))")
    public void generateIdWalletTransferPointcut() {
    }

    @Pointcut(value = "execution(* com.integra.customermgmt.application..*(..))")
    public void generateIdCustomerMgmtPointcut() {
    }

    @Pointcut(value = "execution(* com.integra.authenticationAndAuthorization.application..*(..))")
    public void generateIdAuthenticationAndAuthorizationPointcut() {
    }

    @Pointcut(value = "execution(* com.integra.walletInfoRetrieval.ports.adapter.services ..*(..))")
    public void generateIdwalletInfoRetrievalPointcut() {
    }

    @Pointcut(value = "execution(* com.integra.walletTransferCbdc.application..*(..))")
    public void generateIdWalletTransferCbdcPointcut() {
    }

    @Pointcut(value = "execution(* com.integra.walletTransferCbdc.infrastructure.services..*(..))")
    public void generateIdWalletTransferCbdcInfraPointcut() {
    }

    @Pointcut(value = "execution(* com.integra.walletCommission.application..*(..))")
    public void generateIdWalletCommissionPointcut() {
    }

    @Before(value = "generateIdProgrammngrPointcut() && args(command)")
    public void generateIdProgrammngr(Command command) {
        if (command.correlationId == null || command.correlationId.isBlank()) {
            command.correlationId = correlationIdGenerator.generateCorrelationId();
        }
    }

    @Before(value = "generateIdWalletmgmtPointcut() && args(command)")
    public void generateIdWalletmgmt(Command command) {
        if (command.correlationId == null || command.correlationId.isBlank()) {
            command.correlationId = correlationIdGenerator.generateCorrelationId();
        }
    }

    @Before(value = "generateIdWalletCompliancePointcut() && args(command)")
    public void generateIdWalletCompliance(Command command) {
        if (command.correlationId == null || command.correlationId.isBlank()) {
            command.correlationId = correlationIdGenerator.generateCorrelationId();
        }
    }

    @Before(value = "generateIdWalletTransferPointcut() && args(command)")
    public void generateIdWalletTransfer(Command command) {
        if (command.correlationId == null || command.correlationId.isBlank()) {
            command.correlationId = correlationIdGenerator.generateCorrelationId();
        }
    }

    @Before(value = "generateIdWalletTransferCbdcPointcut() && args(command)")
    public void generateIdWalletTransferCbdc(Command command) {
        if (command.correlationId == null || command.correlationId.isBlank()) {
            command.correlationId = correlationIdGenerator.generateCorrelationId();
        }
    }

    @Before(value = "generateIdWalletTransferCbdcInfraPointcut() && args(command)")
    public void generateIdWalletTransferCbdcInfra(Command command) {
        if (command.correlationId == null || command.correlationId.isBlank()) {
            command.correlationId = correlationIdGenerator.generateCorrelationId();
        }
    }

    @Before(value = "generateIdWalletCommissionPointcut() && args(command)")
    public void generateIdWalletCommission(Command command) {
        if (command.correlationId == null || command.correlationId.isBlank()) {
            command.correlationId = correlationIdGenerator.generateCorrelationId();
        }
    }

    @Before(value = "generateIdCustomerMgmtPointcut() && args(command)")
    public void generateIdCustomerMgmt(Command command) {
        if (command.correlationId == null || command.correlationId.isBlank()) {
            command.correlationId = correlationIdGenerator.generateCorrelationId();
        }
    }

    @Before(value = "generateIdAuthenticationAndAuthorizationPointcut() && args(command)")
    public void generateIdAuthenticationAndAuthorization(Command command) {
        if (command.correlationId == null || command.correlationId.isBlank()) {
            command.correlationId = correlationIdGenerator.generateCorrelationId();
        }
    }

    @Before(value = "generateIdwalletInfoRetrievalPointcut() && args(query)")
    public void generateIdWalletInfoRetrieval(Query query) {
        if (query.correlationId == null || query.correlationId.isBlank()) {
            query.correlationId = correlationIdGenerator.generateCorrelationId();
        }
    }

    /*
     *
     * TranasactionId
     *
     */

    @Before(value = "generateIdProgrammngrPointcut() && args(command)")
    public void generateTransactionIdProgrammngr(Command command) {
        command.transactionId = transactionIdGenerator.generateId();
    }

    @Before(value = "generateIdWalletmgmtPointcut() && args(command)")
    public void generateTransactionIdWalletmgmt(Command command) {
        command.transactionId = transactionIdGenerator.generateId();
    }

    @Before(value = "generateIdWalletCompliancePointcut() && args(command)")
    public void generateTransactionIdWalletCompliance(Command command) {
        command.transactionId = transactionIdGenerator.generateId();
    }

    @Before(value = "generateIdWalletTransferPointcut() && args(command)")
    public void generateTransactionIdWalletTransfer(Command command) {
        if (command.transactionId == null || command.transactionId.isBlank()) {
            command.transactionId = transactionIdGenerator.generateId();
        }
    }

    @Before(value = "generateIdWalletTransferCbdcPointcut() && args(command)")
    public void generateTransactionIdWalletTransferCbdc(Command command) {
        command.transactionId = transactionIdGenerator.generateId();
    }

    @Before(value = "generateIdWalletTransferCbdcInfraPointcut() && args(command)")
    public void generateTransactionIdWalletTransferCbdcInfra(Command command) {
        if (command.transactionId == null || command.transactionId.isBlank()) {
            command.transactionId = transactionIdGenerator.generateId();
        }
    }

    @Before(value = "generateIdWalletCommissionPointcut() && args(command)")
    public void generateTransactionIdWalletCommission(Command command) {
        if (command.transactionId == null || command.transactionId.isBlank()) {
            command.transactionId = transactionIdGenerator.generateId();
        }
    }

    @Before(value = "generateIdCustomerMgmtPointcut() && args(command)")
    public void generateTransactionIdCustomerMgmt(Command command) {
        command.transactionId = transactionIdGenerator.generateId();
    }

    @Before(value = "generateIdAuthenticationAndAuthorizationPointcut() && args(command)")
    public void generateTransactionIdAuthenticationAndAuthorization(
            Command command) {
        command.transactionId = transactionIdGenerator.generateId();
    }

    @Before(value = "generateIdwalletInfoRetrievalPointcut() && args(query)")
    public void generateTransactionIdWalletInfoRetrieval(Query query) {
        query.transactionId = transactionIdGenerator.generateId();
    }
}
