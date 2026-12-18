package com.integra.customermgmt.application.KYC.BankDetails;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.integra.common.AssertionConcern;
import com.integra.common.domain.model.DomainEvent;
import com.integra.common.notification.NotificationPublisher;
import com.integra.customermgmt.application.KYC.BankDetails.command.AddBankDetailsCommand;
import com.integra.customermgmt.application.KYC.BankDetails.command.ChangePrimaryAccountNumberCommand;
import com.integra.customermgmt.domain.model.ProgramManagerId;
import com.integra.customermgmt.domain.model.ProgramManagerService;
import com.integra.customermgmt.domain.model.KYC.MobileNumber;
import com.integra.customermgmt.domain.model.KYC.BankDetails.BankDetails;
import com.integra.customermgmt.domain.model.KYC.BankDetails.BankDetailsDomainService;
import com.integra.customermgmt.domain.model.KYC.BankDetails.BankDetailsRepository;
import com.integra.customermgmt.domain.model.KYC.BankDetails.event.PrimaryBankAccountDetailsChangedEvent;
import com.integra.customermgmt.domain.model.KYC.Person.Person;
import com.integra.customermgmt.domain.model.KYC.Person.PersonID;
import com.integra.customermgmt.domain.model.KYC.Person.PersonRepository;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;

@Service
public class BankDetailsApplicationService extends AssertionConcern {

    private final ProgramManagerService programManagerService;
    private final BankDetailsDomainService bankDetailsDomainService;
    private final PersonRepository personRepository;
    private final NotificationPublisher notificationPublisher;
    private final BankDetailsRepository bankDetailsRepository;

    public BankDetailsApplicationService(BankDetailsRepository bankDetailsRepository,
            ProgramManagerService programManagerService, BankDetailsDomainService bankDetailsDomainService,
            PersonRepository personRepository, NotificationPublisher notificationPublisher) {
        this.programManagerService = programManagerService;
        this.bankDetailsDomainService = bankDetailsDomainService;
        this.personRepository = personRepository;
        this.notificationPublisher = notificationPublisher;
        this.bankDetailsRepository = bankDetailsRepository;
    }

    @Transactional
    public void add(AddBankDetailsCommand command) {

        ProgramManagerId programManagerId = new ProgramManagerId(
                command.programMngrId);

        Boolean isProgramManagerActive = programManagerService.isActive(
                programManagerId);
                
        this.assertActive(
                isProgramManagerActive,
                DefinedErrorCodes.ErrorCodes.PM_NOT_ACTIVE.toString());

        MobileNumber mobileNumber = new MobileNumber(
                command.mobileNumber,
                command.mobileCountryCode);

         Boolean mobileNumberExists =
            personRepository.existsBymobileNumberAndProgramManagerId(
                mobileNumber,
                programManagerId
            );

        this.assertElementExists(
                mobileNumberExists,
                DefinedErrorCodes.ErrorCodes.PERSON_MOBILE_NUMBER_NOT_EXISTS.toString()
            );

        Person person = personRepository.findByMobileNumberAndProgramManagerId(
                mobileNumber,
                programManagerId
        );

        PersonID personID = person.personID();

        List<DomainEvent> events = bankDetailsDomainService.registerBankDetails(
                programManagerId,
                mobileNumber,
                personID);
        this.notificationPublisher.publish(events, command);

    }


    @Transactional
    public void changePrimaryAccountNumber(ChangePrimaryAccountNumberCommand command) {
        ProgramManagerId programManagerId = new ProgramManagerId(
                command.programMngrId);

        Boolean isProgramManagerActive = programManagerService.isActive(
                programManagerId);
                
        this.assertActive(
                isProgramManagerActive,
                DefinedErrorCodes.ErrorCodes.PM_NOT_ACTIVE.toString());
                
        Boolean personExists =
            personRepository.existsByProgramManagerIdAndPersonId(
              command.programMngrId,
                command.personId
            );
        this.assertArgumentTrue(
                personExists,
                DefinedErrorCodes.ErrorCodes.PERSON_ID_NOT_EXISTS.toString()
            );
            
        Boolean bankDetailsExists = bankDetailsRepository.existsById(
                command.programMngrId,
                command.personId
        );

        this.assertElementExists(
                bankDetailsExists,
                DefinedErrorCodes.ErrorCodes.BANK_DETAILS_NOT_EXISTS.toString()
        );
        
        BankDetails bankDetails = bankDetailsRepository.findById(
                command.programMngrId,
                command.personId
        );
        this.bankDetailsDomainService.assertAccountExists(bankDetails.accounts(), command.primaryAccountNumber, command.primaryIfscCode);

        PrimaryBankAccountDetailsChangedEvent event = bankDetails.changePrimaryAccount(
                command.primaryAccountNumber,
                command.primaryIfscCode
        );
        bankDetailsRepository.save(bankDetails);
        notificationPublisher.publish(event,command);
    }
}
