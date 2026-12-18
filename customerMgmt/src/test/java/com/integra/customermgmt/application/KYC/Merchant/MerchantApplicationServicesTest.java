package com.integra.customermgmt.application.KYC.Merchant;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.support.GenericApplicationContext;

import com.integra.customermgmt.application.KYC.Merchant.command.ChangeMerchantEmailAddressCommand;
import com.integra.customermgmt.application.KYC.Merchant.command.ChangeMerchantNameCommand;
import com.integra.customermgmt.application.KYC.Merchant.command.ChangeMerchantPostalAddressCommand;
import com.integra.customermgmt.application.KYC.Merchant.command.ChangeMerchantSettlementAccountCommand;
import com.integra.customermgmt.application.KYC.Merchant.command.RegisterMerchantCommand;
import com.integra.customermgmt.application.KYC.Person.commands.ChangePersonFullNameCommand;
import com.integra.customermgmt.config.appilcation.ApplicationConfig;
import com.integra.customermgmt.config.ports.adapter.messaging.MessagingConfig;

/**
 * MerchantApplicationServicesTest
 */
public class MerchantApplicationServicesTest {

  private static MerchantApplicationServices merchantApplicationServices;
  private static GenericApplicationContext anApplicationContext;

  @BeforeAll
  public static void beforeAllInit() {
    anApplicationContext = new AnnotationConfigApplicationContext(
        ApplicationConfig.class, MessagingConfig.class);
    merchantApplicationServices = anApplicationContext.getBean(MerchantApplicationServices.class);
  }

  @Test
  public void registerMerchantTest() {

    RegisterMerchantCommand aCommand = new RegisterMerchantCommand();

    aCommand.setEmailAddress("ashutoshahitaan1729@gmail.com");

    aCommand.setMobileNumber("8867739707");
    aCommand.setMobileCountryCode("91");

    aCommand.setAddressCity("Bangalore");
    aCommand.setAddressStateProvince("Karnataka");
    aCommand.setAddressCountryCode("IN");
    aCommand.setAddressStreetAddress("176/1 RT Nagar HMT Layout");
    aCommand.setAddressPostalCode("560032");

    aCommand.setMerchantName("ib kart");
    aCommand.setMerchantSettlementAccountNo("1234567890123456");
    aCommand.setMerchantSettlementIfscCode("SBIN0002455");
    aCommand.setProgramManagerId("integra-0001");

    merchantApplicationServices.registerMerchant(aCommand);

  }

  @Test
  public void changeMerchantPostalAddressTest() {

    ChangeMerchantPostalAddressCommand command = new ChangeMerchantPostalAddressCommand();

    command.setAddressCity("Mysore");
    command.setAddressStateProvince("Karnataka");
    command.setAddressCountryCode("IN");
    command.setAddressStreetAddress("176/1 RT Nagar HMT Layout");
    command.setAddressPostalCode("560032");

    command.setMerchantId("918867739707");

    merchantApplicationServices.changePostalAddress(command);

  }

  @Test
  public void changeMerchantEmailAddressTest() {

    ChangeMerchantEmailAddressCommand command = new ChangeMerchantEmailAddressCommand();

    command.setEmailAddress("ashutoshkumar@gmail.com");
    command.setMerchantId("918867739707");

    merchantApplicationServices.changeEmailAddress(command);

  }

  @Test
  public void changeMerchantNameTest() {

    // ChangeMerchantNameCommand command = ChangeMerchantNameCommand();
    //
    // command.setName("ashutosh kumar");
    // command.setMerchanId("918867739707");
    //
    // merchantApplicationServices.changeFullName(command);

  }

  @Test
  public void changeMerchantSettlementAccountTest() {

    ChangeMerchantSettlementAccountCommand command = new ChangeMerchantSettlementAccountCommand();

    command.setAccountNumber("123456000000123456");
    command.setAccountIfsc("SBIN0002468");
    command.setMerchantId("918867739707");

    merchantApplicationServices.changeSettlementAccount(command);

  }
}
