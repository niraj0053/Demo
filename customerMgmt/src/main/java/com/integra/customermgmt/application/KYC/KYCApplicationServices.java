package com.integra.customermgmt.application.KYC;

import co.elastic.apm.api.CaptureTransaction;
import com.integra.common.AssertionConcern;
import com.integra.common.domain.model.DomainEvent;
import com.integra.common.domain.model.ResultWithDomainEvent;
import com.integra.common.notification.NotificationPublisher;
/**
 * KYCApplicationServices
 */
import com.integra.customermgmt.application.KYC.commands.CreateKYCDocumentCommand;
import com.integra.customermgmt.application.KYC.commands.MinimalKycCommand;
import com.integra.customermgmt.application.KYC.commands.PerformFullKycCommand;
import com.integra.customermgmt.application.KYC.commands.PerformNoKycCommand;
import com.integra.customermgmt.domain.model.Customer.CIFNumber;
import com.integra.customermgmt.domain.model.KYC.FullKycData;
import com.integra.customermgmt.domain.model.KYC.KYCDocument;
import com.integra.customermgmt.domain.model.KYC.KYCDocumentRepository;
import com.integra.customermgmt.domain.model.KYC.KYCID;
import com.integra.customermgmt.domain.model.KYC.KYCService;
import com.integra.customermgmt.domain.model.KYC.KycDocumentCreated;
import com.integra.customermgmt.domain.model.KYC.NoKycData;
import com.integra.customermgmt.domain.model.KYC.OfficallyValidDocument;
import com.integra.customermgmt.domain.model.KYC.Person.Person;
import com.integra.customermgmt.domain.model.KYC.Person.PersonID;
import com.integra.customermgmt.domain.model.KYC.Person.PersonRepository;
import com.integra.customermgmt.domain.model.KYC.Person.PersonValidationService;
import com.integra.customermgmt.domain.model.ProgramManagerId;
import com.integra.customermgmt.domain.model.ProgramManagerService;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;
import java.util.List;
import java.util.UUID;
import org.springframework.transaction.annotation.Transactional;

public class KYCApplicationServices extends AssertionConcern {

    private KYCDocumentRepository aKycDocumentRepository;
    private PersonRepository aPersonRepository;
    private PersonValidationService personValidationService;
    private NotificationPublisher aNotificationPublisher;
    private ProgramManagerService programManagerService;

    public KYCApplicationServices(
        KYCDocumentRepository aKycDocumentRepository,
        PersonRepository aPersonRepository,
        PersonValidationService personValidationService,
        NotificationPublisher aNotificationPublisher,
        ProgramManagerService programManagerService
    ) {
        this.aKycDocumentRepository = aKycDocumentRepository;
        this.aPersonRepository = aPersonRepository;
        this.personValidationService = personValidationService;
        this.aNotificationPublisher = aNotificationPublisher;
        this.programManagerService = programManagerService;
    }

    @Transactional
    @CaptureTransaction
    public void createKycDocument(CreateKYCDocumentCommand aCommand) {
        PersonID aPersonID = new PersonID(aCommand.getPersonId());
        KYCID aKycid = new KYCID(UUID.randomUUID().toString());

        ProgramManagerId aProgramManagerId = new ProgramManagerId(
            aCommand.getProgramManagerId()
        );

        Boolean isProgramManagerActive = programManagerService.isActive(
            aProgramManagerId
        );
        this.assertActive(
                isProgramManagerActive,
                DefinedErrorCodes.ErrorCodes.PM_NOT_ACTIVE.toString()
            );

        Boolean personExists =
            aPersonRepository.existsByProgramManagerIdAndPersonId(
                aProgramManagerId.id(),
                aPersonID.id()
            );
        this.assertElementExists(
                personExists,
                DefinedErrorCodes.ErrorCodes.PERSON_ID_NOT_EXISTS.toString()
            );
     
        // Boolean isPersonActive = aPersonService.assertPersonIsActive(
        //     aPersonID,
        //     aProgramManagerId
        // );
        // this.assertActive(
        //         isPersonActive,
        //         DefinedErrorCodes.ErrorCodes.PERSON_NOT_ACTIVE.toString()
        //     );

        personValidationService.assertPersonIsActive(aPersonID, aProgramManagerId);

        ResultWithDomainEvent<KYCDocument, KycDocumentCreated> rwe =
            KYCDocument.create(aPersonID, aKycid, aProgramManagerId);

        aKycDocumentRepository.save(rwe.result);
        aNotificationPublisher.publish(rwe.event, aCommand);
    }

    @Transactional
    public void performMinimalKYC(MinimalKycCommand aCommand) {
        PersonID aPersonId = new PersonID(aCommand.getPersonId());
        ProgramManagerId aProgramManagerId = new ProgramManagerId(
            aCommand.getProgramManagerId()
        );

        Boolean personExists =
            aPersonRepository.existsByProgramManagerIdAndPersonId(
                aProgramManagerId.id(),
                aPersonId.id()
            );
        this.assertElementExists(
                personExists,
                DefinedErrorCodes.ErrorCodes.PERSON_NOT_FOUND.toString()
            );

        personValidationService.assertPersonIsActive(
            aPersonId,
            aProgramManagerId
        );

        KYCDocument aKycDocument =
            aKycDocumentRepository.findKYCDocumentByPersonIdAndProgramManagerId(
                aPersonId,
                aProgramManagerId
            );

        OfficallyValidDocument anOfficallyValidDocument =
            new OfficallyValidDocument(
                aCommand.getOvdType(),
                aCommand.getOvdId(),
                aCommand.getOvdValue()
            );

        KYCService aKycService = new KYCService();
        List<DomainEvent> aDomainEventList = aKycService.performMinimalKyc(
            aKycDocument,
            anOfficallyValidDocument
        );

        aKycDocumentRepository.save(aKycDocument);

        aNotificationPublisher.publish(aDomainEventList, aCommand);
    }

    @Transactional
    public void performFullKYC(PerformFullKycCommand aCommand) {
        PersonID aPersonId = new PersonID(aCommand.getPersonId());
        ProgramManagerId aProgramManagerId = new ProgramManagerId(
            aCommand.getProgramManagerId()
        );

        Boolean personExists =
            aPersonRepository.existsByProgramManagerIdAndPersonId(
                aProgramManagerId.id(),
                aPersonId.id()
            );
        this.assertElementExists(
                personExists,
                DefinedErrorCodes.ErrorCodes.PERSON_NOT_FOUND.toString()
            );

        personValidationService.assertPersonIsActive(
            aPersonId,
            aProgramManagerId
        );

        KYCDocument aKycDocument =
            aKycDocumentRepository.findKYCDocumentByPersonIdAndProgramManagerId(
                aPersonId,
                aProgramManagerId
            );

        FullKycData fullKycData = new FullKycData(aCommand.getFullKycData());

        KYCService aKycService = new KYCService();
        List<DomainEvent> aDomainEventList = aKycService.performFullKyc(
            aKycDocument,
            fullKycData
        );

        aKycDocumentRepository.save(aKycDocument);

        aNotificationPublisher.publish(aDomainEventList, aCommand);
    }

    @Transactional
    public void performNoKYC(PerformNoKycCommand aCommand) {
        PersonID aPersonId = new PersonID(aCommand.getPersonId());
        ProgramManagerId aProgramManagerId = new ProgramManagerId(
            aCommand.getProgramManagerId()
        );

        Boolean personExists =
            aPersonRepository.existsByProgramManagerIdAndPersonId(
                aProgramManagerId.id(),
                aPersonId.id()
            );
        this.assertElementExists(
                personExists,
                DefinedErrorCodes.ErrorCodes.PERSON_NOT_FOUND.toString()
            );

        personValidationService.assertPersonIsActive(
            aPersonId,
            aProgramManagerId
        );

        KYCDocument aKycDocument =
            aKycDocumentRepository.findKYCDocumentByPersonIdAndProgramManagerId(
                aPersonId,
                aProgramManagerId
            );

        NoKycData noKycData = new NoKycData(aCommand.getNoKycData());

        KYCService aKycService = new KYCService();
        List<DomainEvent> aDomainEventList = aKycService.performNoKyc(
            aKycDocument,
            noKycData
        );

        aKycDocumentRepository.save(aKycDocument);

        aNotificationPublisher.publish(aDomainEventList, aCommand);
    }

    @Transactional
    public String getKycType(String cifNumber, String programManagerId) {
        Person person = aPersonRepository.findPersonByCifNumber(
            new CIFNumber(cifNumber),
            new ProgramManagerId(programManagerId)
        );

        personValidationService.assertPersonIsActive(
            person.personID(),
            person.programManagerId()
        );
        KYCDocument kycDocument =
            aKycDocumentRepository.findKYCDocumentByPersonIdAndProgramManagerId(
                person.personID(),
                person.programManagerId()
            );

        return kycDocument.kycType();
    }
}
