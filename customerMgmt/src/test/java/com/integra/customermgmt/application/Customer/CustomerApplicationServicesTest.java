package com.integra.customermgmt.application.Customer;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.support.GenericApplicationContext;

import com.integra.customermgmt.application.Customer.commands.ActivateCustomerCommand;
import com.integra.customermgmt.application.Customer.commands.AddCustomerCommand;
import com.integra.customermgmt.application.Customer.commands.DeactivateCustomerCommand;
import com.integra.customermgmt.application.Customer.commands.SuspendCustomerCommand;
import com.integra.customermgmt.config.appilcation.ApplicationConfig;
import com.integra.customermgmt.config.ports.adapter.messaging.MessagingConfig;

/**
 * CustomerApplicationServicesTest
 */
public class CustomerApplicationServicesTest {

  private static GenericApplicationContext anApplicationContext;
  private static CustomerApplicationServices customerApplicationServices;

  @BeforeAll
  public static void init() {
    anApplicationContext = new AnnotationConfigApplicationContext(ApplicationConfig.class, MessagingConfig.class);
    customerApplicationServices = anApplicationContext.getBean(CustomerApplicationServices.class);
  }

  @Test
  public void addCustomerTest() {

    AddCustomerCommand aCommand = new AddCustomerCommand("917696977711", "integra-0001", "PERSON");
    customerApplicationServices.addCustomer(aCommand);

  }

  @Test
  public void activateCustomerTest() {

    ActivateCustomerCommand activateCustomerCommand = new ActivateCustomerCommand("917696977711");
    customerApplicationServices.activateCustomer(activateCustomerCommand);

  }

  @Test
  public void deactivateCustomerTest() {

    DeactivateCustomerCommand deactivateCommand = new DeactivateCustomerCommand("917696977711");
    customerApplicationServices.deactivateCustomer(deactivateCommand);

  }

  @Test
  public void suspendCustomerTest() {

    SuspendCustomerCommand suspendCustomerCommand = new SuspendCustomerCommand("917696977711");
    customerApplicationServices.suspendCustomer(suspendCustomerCommand);

  }
}
