package com.integra.customermgmt.application.KYC.Person;

import com.integra.customermgmt.application.KYC.Person.commands.AddPersonCommand;
import com.integra.customermgmt.application.KYC.Person.commands.ChangePersonEmailAddressCommand;
import com.integra.customermgmt.application.KYC.Person.commands.ChangePersonFullNameCommand;
import com.integra.customermgmt.application.KYC.Person.commands.ChangePersonPostalAddressCommand;
import com.integra.customermgmt.application.KYC.Person.commands.ChangePersonSettlementAccountCommand;
import com.integra.customermgmt.application.KYC.Person.commands.RegisterPersonCommand;
import com.integra.customermgmt.application.KYC.Person.query.PersonMobileNumberDTO;
import com.integra.customermgmt.config.appilcation.ApplicationConfig;
import com.integra.customermgmt.config.ports.adapter.messaging.MessagingConfig;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.support.GenericApplicationContext;

/**
 * PersonApplicationServicesTest
 */
public class PersonApplicationServicesTest {

    private static PersonApplicationServices personApplicationServices;
    private static GenericApplicationContext genericApplicationContext;

    @BeforeAll
    public static void init() {
        genericApplicationContext = new AnnotationConfigApplicationContext(
            ApplicationConfig.class,
            MessagingConfig.class
        );
        personApplicationServices = genericApplicationContext.getBean(
            PersonApplicationServices.class
        );
    }

    @Test
    public void registerPersonTest() {
        RegisterPersonCommand registerPersonCommand =
            new RegisterPersonCommand();

        registerPersonCommand.setFirstName("Ashutosh");
        registerPersonCommand.setLastName("Ahitan");

        registerPersonCommand.setEmailAddress("ashutoshahitaan1729@gmail.com");

        registerPersonCommand.setMobileNumber("8867739707");
        registerPersonCommand.setMobileCountryCode("91");

        registerPersonCommand.setAddressCity("Bangalore");
        registerPersonCommand.setAddressStateProvince("Karnataka");
        registerPersonCommand.setAddressCountryCode("IN");
        registerPersonCommand.setAddressStreetAddress(
            "176/1 RT Nagar HMT Layout"
        );
        registerPersonCommand.setAddressPostalCode("560032");
        registerPersonCommand.setSettlementAccountNo("967710110006162");
        registerPersonCommand.setSettlementAccountIfscCode("ICIC0002468");
        registerPersonCommand.setProgramManagerId("integra-0001");

        personApplicationServices.registerPerson(registerPersonCommand);
    }

    @Test
    public void addPersonTest() {
        AddPersonCommand command = new AddPersonCommand(
            "918867739707",
            "ibkart"
        );
        personApplicationServices.add(command);
    }

    @Test
    public void changePersonPostalAddressTest() {
        ChangePersonPostalAddressCommand command =
            new ChangePersonPostalAddressCommand();

        command.setAddressCity("Mysore");
        command.setAddressStateProvince("Karnataka");
        command.setAddressCountryCode("IN");
        command.setAddressStreetAddress("176/1 RT Nagar HMT Layout");
        command.setAddressPostalCode("560032");

        command.setPersonId("918867739707");

        personApplicationServices.changePostalAddress(command);
    }

    @Test
    public void changePersonEmailAddressTest() {
        ChangePersonEmailAddressCommand command =
            new ChangePersonEmailAddressCommand();

        command.setEmailAddress("ashutoshkumar@gmail.com");
        command.setPersonId("918867739707");

        personApplicationServices.changeEmailAddress(command);
    }

    @Test
    public void changePersonNameTest() {
        ChangePersonFullNameCommand command = new ChangePersonFullNameCommand();

        command.setFirstName("Ashutosh");
        command.setLastName("kumar");
        command.setPersonId("918867739707");

        personApplicationServices.changeFullName(command);
    }

    @Test
    public void changePersonSettlementAccountTest() {
        ChangePersonSettlementAccountCommand command =
            new ChangePersonSettlementAccountCommand();

        command.setAccountNumber("123456000000123456");
        command.setAccountIfsc("SBIN0002468");
        command.setPersonId("918867739707");

        personApplicationServices.changeSettlementAccount(command);
    }

    @Test
    public void getPersonMobileNumberTest() {
        PersonMobileNumberDTO mobileNumber =
            personApplicationServices.getPersonMobileNumber(
                "918867739707",
                "ibkart"
            );
    }
}
