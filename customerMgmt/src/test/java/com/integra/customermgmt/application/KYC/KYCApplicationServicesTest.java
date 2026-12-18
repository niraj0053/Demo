package com.integra.customermgmt.application.KYC;

import com.integra.customermgmt.application.KYC.commands.CreateKYCDocumentCommand;
import com.integra.customermgmt.application.KYC.commands.MinimalKycCommand;
import com.integra.customermgmt.config.appilcation.ApplicationConfig;
import com.integra.customermgmt.config.ports.adapter.messaging.MessagingConfig;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.support.GenericApplicationContext;

/**
 * KYCApplicationServicesTest
 */
public class KYCApplicationServicesTest {

    private static KYCApplicationServices kycApplicationServices;
    private static GenericApplicationContext anApplicationContext;

    @BeforeAll
    public static void beforeAllInit() {
        anApplicationContext = new AnnotationConfigApplicationContext(
            ApplicationConfig.class,
            MessagingConfig.class
        );
        kycApplicationServices = anApplicationContext.getBean(
            KYCApplicationServices.class
        );
    }

    @Test
    public void createKycDocument() {
        CreateKYCDocumentCommand aCommand = new CreateKYCDocumentCommand();

        aCommand.setPersonId("918867739707");
        aCommand.setProgramManagerId("integra-0001");

        kycApplicationServices.createKycDocument(aCommand);
    }

    @Test
    public void performMinimalKyc() {
        MinimalKycCommand aCommand = new MinimalKycCommand();
        aCommand.setPersonId("918867739707");
        aCommand.setOvdId("412712006443");
        aCommand.setOvdType("AADHAAR");
        aCommand.setOvdValue("encoded aadhaar number");

        kycApplicationServices.performMinimalKYC(aCommand);
    }

    @Test
    public void getKycTypeTest() {
        String kycType = kycApplicationServices.getKycType(
            "367f3e20-5480-4193-b0c0-429572e22c07",
            "ibkart"
        );
    }

    @AfterAll
    public static void after() throws InterruptedException {
        // Thread.sleep(1000 * 20);
        anApplicationContext.close();
    }
}
