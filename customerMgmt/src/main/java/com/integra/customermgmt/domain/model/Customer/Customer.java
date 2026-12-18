package com.integra.customermgmt.domain.model.Customer;

import com.integra.common.domain.model.Entity;
import com.integra.common.domain.model.ResultWithDomainEvent;
import com.integra.customermgmt.domain.model.ProgramManagerId;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;
import lombok.ToString;

/**
 * Customer
 */
@ToString
public class Customer extends Entity {

    enum Status {
        ACTIVE,
        NOT_ACTIVE,
        SUSPENDED,
    }

    public static enum CustomerType {
        PERSON,
        MERCHANT,
    }

    private CustomerId customerId;
    private Status status;
    private CIFNumber cifNumber;
    private ProgramManagerId programManagerId;
    private CustomerType customerType;

    protected Customer() {
        super();
    }

    Customer(
        CustomerId aCustomerId,
        CIFNumber aCifNumber,
        Status aStatus,
        ProgramManagerId aProgramManagerId,
        CustomerType aCustomerType
    ) {
        this();
        this.setCustomerId(aCustomerId);
        this.setCifNumber(aCifNumber);
        this.setStatus(aStatus);
        this.setprogramManagerId(aProgramManagerId);
        this.setCustomerType(aCustomerType);
    }

    public static ResultWithDomainEvent<Customer, CustomerAdded> add(
        CustomerId aCustomerId,
        CIFNumber aCifNumber,
        ProgramManagerId aProgramManagerId,
        CustomerType aCustomerType
    ) {
        Customer aCustomer = new Customer(
            aCustomerId,
            aCifNumber,
            Status.ACTIVE,
            aProgramManagerId,
            aCustomerType
        );
        return new ResultWithDomainEvent<Customer, CustomerAdded>(
            aCustomer,
            new CustomerAdded(aCustomer)
        );
    }

    public CIFNumber cifNumber() {
        return cifNumber;
    }

    public Status status() {
        return status;
    }

    public CustomerId customerId() {
        return this.customerId;
    }

    public ProgramManagerId programManagerId() {
        return programManagerId;
    }

    public CustomerType customerType() {
        return this.customerType;
    }

    public CustomerDeactivated deactivate() {
        this.setStatus(Status.NOT_ACTIVE);
        return new CustomerDeactivated(
            new Customer(
                this.customerId,
                this.cifNumber,
                Status.NOT_ACTIVE,
                this.programManagerId,
                this.customerType
            )
        );
    }

    public CustomerActivated activate() {
        this.setStatus(Status.ACTIVE);
        return new CustomerActivated(
            new Customer(
                this.customerId,
                this.cifNumber,
                Status.ACTIVE,
                this.programManagerId,
                this.customerType
            )
        );
    }

    public CustomerSuspended suspend() {
        this.setStatus(Status.SUSPENDED);
        return new CustomerSuspended(
            new Customer(
                this.customerId,
                this.cifNumber,
                Status.SUSPENDED,
                this.programManagerId,
                this.customerType
            )
        );
    }

    private void setStatus(Status status) {
        this.assertArgumentNotNull(
                status,
                DefinedErrorCodes.ErrorCodes.CUSTOMER_STATUS_REQUIRED.toString()
            );
        this.status = status;
    }

    private void setCifNumber(CIFNumber cifNumber) {
        this.assertArgumentNotNull(
                cifNumber,
                DefinedErrorCodes.ErrorCodes.CIF_NUMBER_REQUIRED.toString()
            );
        this.cifNumber = cifNumber;
    }

    private void setCustomerId(CustomerId aCustomerId) {
        this.assertArgumentNotNull(
                aCustomerId,
                DefinedErrorCodes.ErrorCodes.CUSTOMER_ID_REQUIRED.toString()
            );
        this.customerId = aCustomerId;
    }

    private void setprogramManagerId(ProgramManagerId aProgramManagerId) {
        this.assertArgumentNotNull(
                aProgramManagerId,
                DefinedErrorCodes.ErrorCodes.PROGRAM_MANAGER_ID_REQUIRED.toString()
            );
        this.programManagerId = aProgramManagerId;
    }

    private void setCustomerType(CustomerType aCustomerType) {
        this.assertArgumentNotNull(
                aCustomerType,
                DefinedErrorCodes.ErrorCodes.CUSTOMER_TYPE_REQUIRED.toString()
            );
        this.customerType = aCustomerType;
    }
}
