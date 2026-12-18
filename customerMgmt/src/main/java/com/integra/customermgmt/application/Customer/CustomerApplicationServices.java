package com.integra.customermgmt.application.Customer;

import com.integra.common.AssertionConcern;
import com.integra.common.domain.model.ResultWithDomainEvent;
import com.integra.common.notification.NotificationPublisher;
import com.integra.customermgmt.application.Customer.commands.ActivateCustomerCommand;
import com.integra.customermgmt.application.Customer.commands.AddCustomerCommand;
import com.integra.customermgmt.application.Customer.commands.DeactivateCustomerCommand;
import com.integra.customermgmt.application.Customer.commands.SuspendCustomerCommand;
import com.integra.customermgmt.domain.model.Customer.CIFNumber;
import com.integra.customermgmt.domain.model.Customer.Customer;
import com.integra.customermgmt.domain.model.Customer.CustomerActivated;
import com.integra.customermgmt.domain.model.Customer.CustomerAdded;
import com.integra.customermgmt.domain.model.Customer.CustomerDeactivated;
import com.integra.customermgmt.domain.model.Customer.CustomerId;
import com.integra.customermgmt.domain.model.Customer.CustomerRepository;
import com.integra.customermgmt.domain.model.Customer.CustomerSuspended;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;
import com.integra.customermgmt.domain.model.ProgramManagerId;
import java.util.UUID;
import org.springframework.transaction.annotation.Transactional;

/**
 * CustomerApplicationServices
 */
public class CustomerApplicationServices extends AssertionConcern {

    private CustomerRepository customerRepository;

    private NotificationPublisher aNotificationPublisher;

    public CustomerApplicationServices(
        CustomerRepository aCustomerRepository,
        NotificationPublisher aNotificationPublisher
    ) {
        this.aNotificationPublisher = aNotificationPublisher;
        this.customerRepository = aCustomerRepository;
    }

    @Transactional
    public void addCustomer(AddCustomerCommand aCommand) {
        CIFNumber aCifNumber = new CIFNumber(UUID.randomUUID().toString());
        CustomerId aCustomerId = new CustomerId(aCommand.getCustomerId());

        Boolean customerExists = customerRepository.existsByCustomerId(
            aCustomerId
        );
        this.assertArgumentFalse(
                customerExists,
                DefinedErrorCodes.ErrorCodes.CUSTOMER_ALREADY_EXISTS.toString()
            );

        ProgramManagerId aProgramManagerId = new ProgramManagerId(
            aCommand.getProgramManagerId()
        );

        ResultWithDomainEvent<Customer, CustomerAdded> rwe = Customer.add(
            aCustomerId,
            aCifNumber,
            aProgramManagerId,
            Customer.CustomerType.valueOf(aCommand.getCustomerType())
        );

        customerRepository.save(rwe.result);

        this.aNotificationPublisher.publish(rwe.event, aCommand);
    }

    @Transactional
    public void activateCustomer(ActivateCustomerCommand aCommand) {
        CustomerId aCustomerId = new CustomerId(aCommand.getCustomerId());

        Customer aCustomer =
            this.customerRepository.findCustomerByCustomerId(aCustomerId);

        CustomerActivated event = aCustomer.activate();

        customerRepository.save(aCustomer);

        aNotificationPublisher.publish(event, aCommand);
    }

    @Transactional
    public void deactivateCustomer(DeactivateCustomerCommand aCommand) {
        CustomerId aCustomerId = new CustomerId(aCommand.getCustomerId());

        Customer aCustomer =
            this.customerRepository.findCustomerByCustomerId(aCustomerId);

        CustomerDeactivated event = aCustomer.deactivate();

        customerRepository.save(aCustomer);

        aNotificationPublisher.publish(event, aCommand);
    }

    @Transactional
    public void suspendCustomer(SuspendCustomerCommand aCommand) {
        CustomerId aCustomerId = new CustomerId(aCommand.getCustomerId());

        Customer aCustomer =
            this.customerRepository.findCustomerByCustomerId(aCustomerId);

        CustomerSuspended event = aCustomer.suspend();

        customerRepository.save(aCustomer);

        aNotificationPublisher.publish(event, aCommand);
    }
}
