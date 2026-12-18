package com.integra.customermgmt.application.KYC.Person;

import com.integra.common.AssertionConcern;
import com.integra.common.domain.model.DomainEvent;
import com.integra.common.domain.model.ResultWithDomainEvent;
import com.integra.common.notification.NotificationPublisher;
import com.integra.customermgmt.application.KYC.Person.commands.ActivatePersonCommand;
import com.integra.customermgmt.application.KYC.Person.commands.AddPersonCommand;
import com.integra.customermgmt.application.KYC.Person.commands.BlockPersonCommand;
import com.integra.customermgmt.application.KYC.Person.commands.ChangeCustomFeildCommand;
import com.integra.customermgmt.application.KYC.Person.commands.ChangePersonCustomFieldsCommand;
import com.integra.customermgmt.application.KYC.Person.commands.ChangePersonEmailAddressCommand;
import com.integra.customermgmt.application.KYC.Person.commands.ChangePersonFullNameCommand;
import com.integra.customermgmt.application.KYC.Person.commands.ChangePersonGroupCommand;
import com.integra.customermgmt.application.KYC.Person.commands.ChangePersonMobileNumberCommand;
import com.integra.customermgmt.application.KYC.Person.commands.ChangePersonContactInfoCommand;
import com.integra.customermgmt.application.KYC.Person.commands.ChangePersonPostalAddressCommand;
import com.integra.customermgmt.application.KYC.Person.commands.ChangePersonSettlementAccountCommand;
import com.integra.customermgmt.application.KYC.Person.commands.ChangeSearchKeyCommand;
import com.integra.customermgmt.application.KYC.Person.commands.PersonProfileUpdateCommand;
import com.integra.customermgmt.application.KYC.Person.commands.RegisterPersonCommand;
import com.integra.customermgmt.application.KYC.Person.commands.SuspendPersonCommand;
import com.integra.customermgmt.application.KYC.Person.query.PersonDetailsDTO;
import com.integra.customermgmt.application.KYC.Person.query.PersonMobileNumberDTO;
import com.integra.customermgmt.domain.model.BrokerId;
import com.integra.customermgmt.domain.model.Customer.CIFNumber;
import com.integra.customermgmt.domain.model.Group.GroupId;
import com.integra.customermgmt.domain.model.Group.GroupRepository;
import com.integra.customermgmt.domain.model.KYC.Account;
import com.integra.customermgmt.domain.model.KYC.ContactInformation;
import com.integra.customermgmt.domain.model.KYC.CustomFieldServices;
import com.integra.customermgmt.domain.model.KYC.CustomFields.CustomFieldId;
import com.integra.customermgmt.domain.model.KYC.EmailAddress;
import com.integra.customermgmt.domain.model.KYC.MobileNumber;
import com.integra.customermgmt.domain.model.KYC.Person.CustomFieldChanged;
import com.integra.customermgmt.domain.model.KYC.Person.FullName;
import com.integra.customermgmt.domain.model.KYC.Person.Person;
import com.integra.customermgmt.domain.model.KYC.Person.PersonActivated;
import com.integra.customermgmt.domain.model.KYC.Person.PersonAdded;
import com.integra.customermgmt.domain.model.KYC.Person.PersonBlocked;
import com.integra.customermgmt.domain.model.KYC.Person.PersonCustomFieldService;
import com.integra.customermgmt.domain.model.KYC.Person.PersonEmailAddressChanged;
import com.integra.customermgmt.domain.model.KYC.Person.PersonFullNameChanged;
import com.integra.customermgmt.domain.model.KYC.Person.PersonGroupChanged;
import com.integra.customermgmt.domain.model.KYC.Person.PersonID;
import com.integra.customermgmt.domain.model.KYC.Person.PersonMobileNumberChanged;
import com.integra.customermgmt.domain.model.KYC.Person.PersonPermissionService;
import com.integra.customermgmt.domain.model.KYC.Person.PersonPostalAddressChanged;
import com.integra.customermgmt.domain.model.KYC.Person.PersonProfileService;
import com.integra.customermgmt.domain.model.KYC.Person.PersonProfileUpdatedEvent;
import com.integra.customermgmt.domain.model.KYC.Person.PersonRegistered;
import com.integra.customermgmt.domain.model.KYC.Person.PersonRepository;
import com.integra.customermgmt.domain.model.KYC.Person.PersonSettlementAccountChanged;
import com.integra.customermgmt.domain.model.KYC.Person.PersonSuspended;
import com.integra.customermgmt.domain.model.KYC.Person.PersonValidationService;
import com.integra.customermgmt.domain.model.KYC.Person.SearchKeyChanged;
import com.integra.customermgmt.domain.model.KYC.PostalAddress;
import com.integra.customermgmt.domain.model.ProgramManagerId;
import com.integra.customermgmt.domain.model.ProgramManagerService;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.transaction.annotation.Transactional;

/**
 * PersonApplicationServices
 */
public class PersonApplicationServices extends AssertionConcern {

        private PersonRepository aPersonRepository;
        private PersonProfileService personProfileService;
        private PersonCustomFieldService personCustomFieldService;
        private PersonPermissionService personPermissionService;
        private PersonValidationService personValidationService;
        private NotificationPublisher aNotificationPublisher;
        private ProgramManagerService programManagerService;
        private CustomFieldServices customFieldServices;
        private GroupRepository groupRepository;

        public PersonApplicationServices(
                        PersonRepository aPersonRepository,
                        PersonProfileService personProfileService,
                        PersonCustomFieldService personCustomFieldService,
                        PersonPermissionService personPermissionService,
                        PersonValidationService personValidationService,
                        NotificationPublisher aNotificationPublisher,
                        ProgramManagerService programManagerService,
                        CustomFieldServices customFieldServices,
                        GroupRepository groupRepository) {
                super();
                this.aPersonRepository = aPersonRepository;
                this.personProfileService = personProfileService;
                this.personCustomFieldService = personCustomFieldService;
                this.personPermissionService = personPermissionService;
                this.personValidationService = personValidationService;
                this.aNotificationPublisher = aNotificationPublisher;
                this.programManagerService = programManagerService;
                this.customFieldServices = customFieldServices;
                this.groupRepository = groupRepository;
        }

        @Transactional
        public void registerPerson(RegisterPersonCommand aCommand) {
                ProgramManagerId programManagerId = new ProgramManagerId(
                                aCommand.getProgramManagerId());
                Boolean isProgramManagerActive = programManagerService.isActive(
                                programManagerId);
                this.assertActive(
                                isProgramManagerActive,
                                DefinedErrorCodes.ErrorCodes.PM_NOT_ACTIVE.toString());

                Map<String, Object> customFields = aCommand.getCustomFields() == null
                                ? new HashMap<>()
                                : aCommand.getCustomFields();
                Boolean allCustomFieldsExists = this.customFieldServices.customFieldsPresent(
                                programManagerId,
                                this.customFieldServices.getAllCustomFieldNames(
                                                customFields));
                this.assertStateTrue(
                                allCustomFieldsExists,
                                DefinedErrorCodes.ErrorCodes.REQUIRED_CUSTOM_FIELD_NOT_PROVIDED.toString());

                Map<String, Object> mandatoryCustomFields = this.customFieldServices.getMandatoryCustomFields(
                                programManagerId,
                                customFields);

                this.personCustomFieldService.assertCustomFieldsUnique(programManagerId, mandatoryCustomFields);

                MobileNumber aMobileNumber = new MobileNumber(
                                aCommand.getMobileNumber(),
                                aCommand.getMobileCountryCode());
                this.personCustomFieldService.assertMobileNumberNotExists(
                                programManagerId,
                                aMobileNumber);

                Map<String, String> searchKeysValues = this.customFieldServices.getSearchKeysValues(
                                programManagerId,
                                customFields);

                PersonID aPersonID = PersonCustomFieldService.generatePersonId(
                                aCommand.getPersonId(),
                                aMobileNumber);

                Boolean personExists = aPersonRepository.existsByProgramManagerIdAndPersonId(
                                programManagerId.id(),
                                aPersonID.id());

                this.assertElementNotExists(
                                personExists,
                                DefinedErrorCodes.ErrorCodes.PERSON_ALREADY_REGISTERED_WITH_THIS_PERSON_ID.toString());

                FullName aFullName = new FullName(
                                aCommand.getFirstName(),
                                aCommand.getLastName());
                EmailAddress anEmailAddress = new EmailAddress(
                                aCommand.getEmailAddress());
                Account aSettlementAccount = new Account(
                                aCommand.getSettlementAccountNo(),
                                aCommand.getSettlementAccountIfscCode());

                PostalAddress aPostalAddress = new PostalAddress(
                                aCommand.getAddressStreetAddress(),
                                aCommand.getAddressCity(),
                                aCommand.getAddressStateProvince(),
                                aCommand.getAddressPostalCode(),
                                aCommand.getAddressCountryCode());

                ContactInformation aContactInformation = new ContactInformation(
                                anEmailAddress,
                                aPostalAddress,
                                aMobileNumber);
                ProgramManagerId aProgramManagerId = new ProgramManagerId(
                                aCommand.getProgramManagerId());

                GroupId groupId = new GroupId(aCommand.getGroupId());
                Boolean groupIdExists = groupRepository.existsByGroupIdAndProgramMngrId(
                                groupId,
                                aProgramManagerId);
                this.assertElementExists(
                                groupIdExists,
                                DefinedErrorCodes.ErrorCodes.GROUP_ID_NOT_EXISTS.toString());

                CIFNumber cifNumber = new CIFNumber(UUID.randomUUID().toString());

                BrokerId brokerId = new BrokerId(aCommand.getBrokerId());

                personPermissionService.assertBrokerCanRegisterPerson(
                                aProgramManagerId,
                                brokerId,
                                groupId);

                ResultWithDomainEvent<Person, PersonRegistered> rwe = Person.register(
                                aFullName,
                                aContactInformation,
                                aPersonID,
                                aSettlementAccount,
                                aProgramManagerId,
                                groupId,
                                cifNumber,
                                mandatoryCustomFields,
                                searchKeysValues,
                                brokerId);

                aPersonRepository.save(rwe.result);
                aNotificationPublisher.publish(rwe.event, aCommand);
        }

        @Transactional
        public void add(AddPersonCommand aCommand) {
                PersonID aPersonID = new PersonID(aCommand.getPersonId());
                ProgramManagerId programManagerId = new ProgramManagerId(
                                aCommand.getProgramManagerId());
                Boolean personExists = aPersonRepository.existsByProgramManagerIdAndPersonId(
                                programManagerId.id(),
                                aPersonID.id());
                this.assertArgumentTrue(
                                personExists,
                                DefinedErrorCodes.ErrorCodes.PERSON_NOT_EXISTS_ID.toString());

                Person aPerson = aPersonRepository.getPersonByPersonIDAndProgramManagerId(
                                aPersonID,
                                programManagerId);

                PersonAdded event = aPerson.add(aPerson.cifNumber());

                aPersonRepository.save(aPerson);

                aNotificationPublisher.publish(event, aCommand);
        }

        @Transactional
        public void changePostalAddress(ChangePersonPostalAddressCommand aCommand) {
                ProgramManagerId programManagerId = new ProgramManagerId(
                                aCommand.getProgramManagerId());

                Boolean isProgramManagerActive = programManagerService.isActive(
                                programManagerId);
                this.assertActive(
                                isProgramManagerActive,
                                DefinedErrorCodes.ErrorCodes.PM_NOT_ACTIVE.toString());

                PersonID aPersonID = new PersonID(aCommand.getPersonId());

                Boolean personExists = aPersonRepository.existsByProgramManagerIdAndPersonId(
                                programManagerId.id(),
                                aPersonID.id());
                this.assertElementExists(
                                personExists,
                                DefinedErrorCodes.ErrorCodes.PERSON_ID_NOT_EXISTS.toString());

                personValidationService.assertPersonIsActive(aPersonID, programManagerId);

                PostalAddress aPostalAddress = new PostalAddress(
                                aCommand.getAddressStreetAddress(),
                                aCommand.getAddressCity(),
                                aCommand.getAddressStateProvince(),
                                aCommand.getAddressPostalCode(),
                                aCommand.getAddressCountryCode());

                Person aPerson = aPersonRepository.getPersonByPersonIDAndProgramManagerId(
                                aPersonID,
                                programManagerId);

                ContactInformation aContactInformation = aPerson
                                .contactInformation()
                                .changePostalAddress(aPostalAddress);

                PersonPostalAddressChanged event = aPerson.changePostalAddress(
                                aContactInformation);

                aPersonRepository.save(aPerson);

                aNotificationPublisher.publish(event, aCommand);
        }

        @Transactional
        public void changeFullName(ChangePersonFullNameCommand aCommand) {
                ProgramManagerId programManagerId = new ProgramManagerId(
                                aCommand.getProgramManagerId());

                Boolean isProgramManagerActive = programManagerService.isActive(
                                programManagerId);
                this.assertActive(
                                isProgramManagerActive,
                                DefinedErrorCodes.ErrorCodes.PM_NOT_ACTIVE.toString());

                PersonID aPersonID = new PersonID(aCommand.getPersonId());

                Boolean personExists = aPersonRepository.existsByProgramManagerIdAndPersonId(
                                programManagerId.id(),
                                aPersonID.id());
                this.assertElementExists(
                                personExists,
                                DefinedErrorCodes.ErrorCodes.PERSON_ID_NOT_EXISTS.toString());

               personValidationService.assertPersonIsActive(aPersonID, programManagerId);

                FullName aFullName = new FullName(
                                aCommand.getFirstName(),
                                aCommand.getLastName());

                Person aPerson = aPersonRepository.getPersonByPersonIDAndProgramManagerId(
                                aPersonID,
                                programManagerId);

                PersonFullNameChanged event = aPerson.changeName(aFullName);

                aPersonRepository.save(aPerson);

                aNotificationPublisher.publish(event, aCommand);
        }

        @Transactional
        public void changeEmailAddress(ChangePersonEmailAddressCommand aCommand) {
                ProgramManagerId programManagerId = new ProgramManagerId(
                                aCommand.getProgramManagerId());

                Boolean isProgramManagerActive = programManagerService.isActive(
                                programManagerId);
                this.assertActive(
                                isProgramManagerActive,
                                DefinedErrorCodes.ErrorCodes.PM_NOT_ACTIVE.toString());

                PersonID aPersonID = new PersonID(aCommand.getPersonId());

                Boolean personExists = aPersonRepository.existsByProgramManagerIdAndPersonId(
                                programManagerId.id(),
                                aPersonID.id());
                this.assertElementExists(
                                personExists,
                                DefinedErrorCodes.ErrorCodes.PERSON_ID_NOT_EXISTS.toString());

                personValidationService.assertPersonIsActive(aPersonID, programManagerId);

                EmailAddress anEmailAddress = new EmailAddress(
                                aCommand.getEmailAddress());
                Person aPerson = aPersonRepository.getPersonByPersonIDAndProgramManagerId(
                                aPersonID,
                                programManagerId);

                ContactInformation aContactInformation = aPerson
                                .contactInformation()
                                .changeEmailAddress(anEmailAddress);

                PersonEmailAddressChanged event = aPerson.changeEmailAddress(
                                aContactInformation);

                aPersonRepository.save(aPerson);

                aNotificationPublisher.publish(event, aCommand);
        }

        @Transactional
        public void changeMobileNumber(ChangePersonMobileNumberCommand aCommand) {
                ProgramManagerId programManagerId = new ProgramManagerId(
                                aCommand.getProgramManagerId());

                Boolean isProgramManagerActive = programManagerService.isActive(
                                programManagerId);
                this.assertActive(
                                isProgramManagerActive,
                                DefinedErrorCodes.ErrorCodes.PM_NOT_ACTIVE.toString());

                PersonID aPersonID = new PersonID(aCommand.getPersonId());

                Boolean personExists = aPersonRepository.existsByProgramManagerIdAndPersonId(
                                programManagerId.id(),
                                aPersonID.id());
                this.assertElementExists(
                                personExists,
                                DefinedErrorCodes.ErrorCodes.PERSON_ID_NOT_EXISTS.toString());

                personValidationService.assertPersonIsActive(aPersonID, programManagerId);

                MobileNumber aMobileNumber = new MobileNumber(
                                aCommand.getMobileNumber(),
                                aCommand.getMobileCountryCode());

                Boolean mobileNumberExists = aPersonRepository.existsBymobileNumberAndProgramManagerId(
                                aMobileNumber,
                                programManagerId);

                this.assertElementNotExists(
                                mobileNumberExists,
                                DefinedErrorCodes.ErrorCodes.PERSON_MOBILE_NUMBER_ALREADY_EXISTS.toString());

                Person aPerson = aPersonRepository.getPersonByPersonIDAndProgramManagerId(
                                aPersonID,
                                programManagerId);

                ContactInformation aContactInformation = aPerson
                                .contactInformation()
                                .changeMobileNumber(aMobileNumber);

                PersonMobileNumberChanged event = aPerson.changeMobileNumber(
                                aContactInformation);

                aPersonRepository.save(aPerson);

                aNotificationPublisher.publish(event, aCommand);
        }

        @Transactional
        public void changeSettlementAccount(
                        ChangePersonSettlementAccountCommand aCommand) {
                ProgramManagerId programManagerId = new ProgramManagerId(
                                aCommand.getProgramManagerId());

                Boolean isProgramManagerActive = programManagerService.isActive(
                                programManagerId);
                this.assertActive(
                                isProgramManagerActive,
                                DefinedErrorCodes.ErrorCodes.PM_NOT_ACTIVE.toString());

                PersonID aPersonID = new PersonID(aCommand.getPersonId());

                Boolean personExists = aPersonRepository.existsByProgramManagerIdAndPersonId(
                                programManagerId.id(),
                                aPersonID.id());
                this.assertElementExists(
                                personExists,
                                DefinedErrorCodes.ErrorCodes.PERSON_ID_NOT_EXISTS.toString());

               personValidationService.assertPersonIsActive(aPersonID, programManagerId);

                Account aSettlementAccount = new Account(
                                aCommand.getAccountNumber(),
                                aCommand.getAccountIfsc());

                Person aPerson = aPersonRepository.getPersonByPersonIDAndProgramManagerId(
                                aPersonID,
                                programManagerId);

                PersonSettlementAccountChanged event = aPerson.changeSettlementAccount(
                                aSettlementAccount);

                aPersonRepository.save(aPerson);

                aNotificationPublisher.publish(event, aCommand);
        }

        @Transactional
        public PersonMobileNumberDTO getPersonMobileNumber(
                        String personId,
                        String programMngrId) {
                ProgramManagerId programManagerId = new ProgramManagerId(programMngrId);

                Boolean isProgramManagerActive = programManagerService.isActive(
                                programManagerId);
                this.assertActive(
                                isProgramManagerActive,
                                DefinedErrorCodes.ErrorCodes.PM_NOT_ACTIVE.toString());

                PersonID aPersonID = new PersonID(personId);

                Boolean personExists = aPersonRepository.existsByProgramManagerIdAndPersonId(
                                programManagerId.id(),
                                aPersonID.id());
                this.assertElementExists(
                                personExists,
                                DefinedErrorCodes.ErrorCodes.PERSON_ID_NOT_EXISTS.toString());

               personValidationService.assertPersonIsActive(aPersonID, programManagerId);

                Person person = aPersonRepository.getPersonByPersonIDAndProgramManagerId(
                                new PersonID(personId),
                                programManagerId);

                PersonMobileNumberDTO mobileNumberDTO = new PersonMobileNumberDTO(
                                person.contactInformation().mobileNumber().number(),
                                person.contactInformation().mobileNumber().countryCode());

                return mobileNumberDTO;
        }

        @Transactional
        public PersonDetailsDTO getPersonDetails(
                        String mobileNumber,
                        String personId,
                        String programManagerId) {
                PersonDetailsDTO dto = null;
                ProgramManagerId aProgramManagerId = new ProgramManagerId(
                                programManagerId);
                Boolean isProgramManagerActive = programManagerService.isActive(
                                aProgramManagerId);
                this.assertActive(
                                isProgramManagerActive,
                                DefinedErrorCodes.ErrorCodes.PM_NOT_ACTIVE.toString());

                PersonID aPersonID = new PersonID(personId);

                Boolean personExists = aPersonRepository.existsByProgramManagerIdAndPersonId(
                                aProgramManagerId.id(),
                                aPersonID.id());
                this.assertElementExists(
                                personExists,
                                DefinedErrorCodes.ErrorCodes.PERSON_ID_NOT_EXISTS.toString());

                if (mobileNumber != null && personId == null)
                        dto = this.getPersonDetailsByMobileNumber(
                                        "00",
                                        mobileNumber,
                                        programManagerId);
                else if (personId != null && mobileNumber == null)
                        dto = this.getPersonDetailsByPersonId(personId, programManagerId);
                else if (personId == null && mobileNumber == null)
                        this.assertStateTrue(
                                        false,
                                        DefinedErrorCodes.ErrorCodes.PLEASE_PROVIDE_AT_LEAST_ONE_PARAMETER.toString());

                return dto;
        }

        @Transactional
        public PersonDetailsDTO getPersonDetailsByMobileNumber(
                        String countryCode,
                        String number,
                        String programManagerId) {
                MobileNumber mobileNumber = new MobileNumber(number, countryCode);

                ProgramManagerId aProgramManagerId = new ProgramManagerId(
                                programManagerId);

                Boolean isProgramManagerActive = programManagerService.isActive(
                                aProgramManagerId);
                this.assertActive(
                                isProgramManagerActive,
                                DefinedErrorCodes.ErrorCodes.PM_NOT_ACTIVE.toString());

                Boolean personExists = aPersonRepository.existsBymobileNumberAndProgramManagerId(
                                mobileNumber,
                                aProgramManagerId);
                this.assertElementExists(
                                personExists,
                                DefinedErrorCodes.ErrorCodes.PERSON_MOBILE_NUMBER_NOT_EXISTS.toString());

                Person person = aPersonRepository.findByMobileNumberAndProgramManagerId(
                                mobileNumber,
                                aProgramManagerId);

                PersonDetailsDTO personDetailsDTO = new PersonDetailsDTO(
                                person.personID().id(),
                                person.cifNumber().id(),
                                person.programManagerId().id());

                return personDetailsDTO;
        }

        @Transactional
        public PersonDetailsDTO getPersonDetailsByPersonId(
                        String personId,
                        String programManagerId) {
                PersonID personID = new PersonID(personId);

                ProgramManagerId aProgramManagerId = new ProgramManagerId(
                                programManagerId);

                Boolean isProgramManagerActive = programManagerService.isActive(
                                aProgramManagerId);
                this.assertActive(
                                isProgramManagerActive,
                                DefinedErrorCodes.ErrorCodes.PM_NOT_ACTIVE.toString());

                Boolean personExists = aPersonRepository.existsByProgramManagerIdAndPersonId(
                                aProgramManagerId.id(),
                                personID.id());
                this.assertElementExists(
                                personExists,
                                DefinedErrorCodes.ErrorCodes.PERSON_ID_NOT_EXISTS.toString());

                Person person = aPersonRepository.getPersonByPersonIDAndProgramManagerId(
                                personID,
                                aProgramManagerId);

                PersonDetailsDTO personDetailsDTO = new PersonDetailsDTO(
                                personID.id(),
                                person.cifNumber().id(),
                                person.programManagerId().id());

                return personDetailsDTO;
        }

        @Transactional
        public String getCifNumber(String personId, String programManagerId) {
                PersonID aPersonID = new PersonID(personId);

                ProgramManagerId aProgramManagerId = new ProgramManagerId(
                                programManagerId);

                Boolean isProgramManagerActive = programManagerService.isActive(
                                aProgramManagerId);
                this.assertActive(
                                isProgramManagerActive,
                                DefinedErrorCodes.ErrorCodes.PM_NOT_ACTIVE.toString());

                Boolean personExists = aPersonRepository.existsByProgramManagerIdAndPersonId(
                                aProgramManagerId.id(),
                                aPersonID.id());
                this.assertElementExists(
                                personExists,
                                DefinedErrorCodes.ErrorCodes.PERSON_ID_NOT_EXISTS.toString());

                Person person = aPersonRepository.getPersonByPersonIDAndProgramManagerId(
                                aPersonID,
                                aProgramManagerId);
                return person.cifNumber().id();
        }

        @Transactional
        public void activatePerson(ActivatePersonCommand aCommand) {
                ProgramManagerId programManagerId = new ProgramManagerId(
                                aCommand.getProgramMngrId());
                Boolean isProgramManagerActive = programManagerService.isActive(
                                programManagerId);
                this.assertActive(
                                isProgramManagerActive,
                                DefinedErrorCodes.ErrorCodes.PM_NOT_ACTIVE.toString());

                PersonID aPersonID = new PersonID(aCommand.getPersonId());
                Boolean personExists = aPersonRepository.existsByProgramManagerIdAndPersonId(
                                programManagerId.id(),
                                aPersonID.id());
                this.assertElementExists(
                                personExists,
                                DefinedErrorCodes.ErrorCodes.PERSON_ID_NOT_EXISTS.toString());

                Person person = aPersonRepository.getPersonByPersonIDAndProgramManagerId(
                                aPersonID,
                                programManagerId);

                PersonActivated event = person.activate(aCommand.getReasonToActivate());

                aPersonRepository.save(person);

                aNotificationPublisher.publish(event, aCommand);
        }

        @Transactional
        // method to block person
        public void blockPerson(BlockPersonCommand aCommand) {
                ProgramManagerId programManagerId = new ProgramManagerId(
                                aCommand.getProgramMngrId());

                Boolean isProgramManagerActive = programManagerService.isActive(
                                programManagerId);
                this.assertActive(
                                isProgramManagerActive,
                                DefinedErrorCodes.ErrorCodes.PM_NOT_ACTIVE.toString());

                PersonID aPersonID = new PersonID(aCommand.getPersonId());
                Boolean personExists = aPersonRepository.existsByProgramManagerIdAndPersonId(
                                programManagerId.id(),
                                aPersonID.id());
                this.assertElementExists(
                                personExists,
                                DefinedErrorCodes.ErrorCodes.PERSON_ID_NOT_EXISTS.toString());

                Person person = aPersonRepository.getPersonByPersonIDAndProgramManagerId(
                                aPersonID,
                                programManagerId);

                PersonBlocked event = person.block(aCommand.getReasonToBlock());

                aPersonRepository.save(person);

                aNotificationPublisher.publish(event, aCommand);
        }

        @Transactional
        // method to suspend person
        public void suspendPerson(SuspendPersonCommand aCommand) {
                ProgramManagerId programManagerId = new ProgramManagerId(
                                aCommand.getProgramMngrId());

                Boolean isProgramManagerActive = programManagerService.isActive(
                                programManagerId);
                this.assertActive(
                                isProgramManagerActive,
                                DefinedErrorCodes.ErrorCodes.PM_NOT_ACTIVE.toString());

                PersonID aPersonID = new PersonID(aCommand.getPersonId());
                Boolean personExists = aPersonRepository.existsByProgramManagerIdAndPersonId(
                                programManagerId.id(),
                                aPersonID.id());
                this.assertElementExists(
                                personExists,
                                DefinedErrorCodes.ErrorCodes.PERSON_ID_NOT_EXISTS.toString());

                Person person = aPersonRepository.getPersonByPersonIDAndProgramManagerId(
                                aPersonID,
                                programManagerId);

                PersonSuspended event = person.suspend(aCommand.getReasonToSuspend());

                aPersonRepository.save(person);

                aNotificationPublisher.publish(event, aCommand);
        }

        @Transactional
        public Boolean isActive(String personId, String programManagerId) {
                PersonID aPersonID = new PersonID(personId);
                ProgramManagerId aProgramManagerId = new ProgramManagerId(
                                programManagerId);

                Boolean isProgramManagerActive = programManagerService.isActive(
                                aProgramManagerId);
                this.assertActive(
                                isProgramManagerActive,
                                DefinedErrorCodes.ErrorCodes.PM_NOT_ACTIVE.toString());

                Boolean personExists = aPersonRepository.existsByProgramManagerIdAndPersonId(
                                aProgramManagerId.id(),
                                aPersonID.id());
                this.assertElementExists(
                                personExists,
                                DefinedErrorCodes.ErrorCodes.PERSON_ID_NOT_EXISTS.toString());
                Person person = aPersonRepository.getPersonByPersonIDAndProgramManagerId(
                                aPersonID,
                                aProgramManagerId);

                return person.currentStatus().isActive();
        }

        @Transactional
        public Map<String, Object> getCustomFields(
                        String personId,
                        String programManagerId) {
                PersonID aPersonID = new PersonID(personId);
                ProgramManagerId aProgramManagerId = new ProgramManagerId(
                                programManagerId);

                Boolean isProgramManagerActive = programManagerService.isActive(
                                aProgramManagerId);
                this.assertActive(
                                isProgramManagerActive,
                                DefinedErrorCodes.ErrorCodes.PM_NOT_ACTIVE.toString());

                Boolean personExists = aPersonRepository.existsByProgramManagerIdAndPersonId(
                                aProgramManagerId.id(),
                                aPersonID.id());
                this.assertElementExists(
                                personExists,
                                DefinedErrorCodes.ErrorCodes.PERSON_ID_NOT_EXISTS.toString());

                Map<String, Object> customFields = personCustomFieldService.findCustomFields(
                                aProgramManagerId,
                                aPersonID);

                return customFields;
        }

        @Transactional
        public String getCustomFieldById(
                        String personId,
                        String programManagerId,
                        String customFieldId) {
                PersonID aPersonID = new PersonID(personId);
                ProgramManagerId aProgramManagerId = new ProgramManagerId(
                                programManagerId);

                Boolean isProgramManagerActive = programManagerService.isActive(
                                aProgramManagerId);
                this.assertActive(
                                isProgramManagerActive,
                                DefinedErrorCodes.ErrorCodes.PM_NOT_ACTIVE.toString());

                Boolean personExists = aPersonRepository.existsByProgramManagerIdAndPersonId(
                                aProgramManagerId.id(),
                                aPersonID.id());
                this.assertElementExists(
                                personExists,
                                DefinedErrorCodes.ErrorCodes.PERSON_ID_NOT_EXISTS.toString());

                return personCustomFieldService.findCustomFieldValueById(
                                aProgramManagerId,
                                aPersonID,
                                customFieldId);
        }

        @Transactional
        public void updateCustomField(ChangeCustomFeildCommand aCommand) {
                ProgramManagerId aProgramManagerId = new ProgramManagerId(
                                aCommand.getProgramManagerId());

                Boolean isProgramManagerActive = programManagerService.isActive(
                                aProgramManagerId);
                this.assertActive(
                                isProgramManagerActive,
                                DefinedErrorCodes.ErrorCodes.PM_NOT_ACTIVE.toString());

                PersonID aPersonID = new PersonID(aCommand.getPersonId());
                Boolean personExists = aPersonRepository.existsByProgramManagerIdAndPersonId(
                                aProgramManagerId.id(),
                                aPersonID.id());
                this.assertElementExists(
                                personExists,
                                DefinedErrorCodes.ErrorCodes.PERSON_ID_NOT_EXISTS.toString());

                personCustomFieldService.assertCustomFieldValueValid(
                                aProgramManagerId,
                                aCommand.getCustomFieldId(),
                                aCommand.getCustomFieldValue());

                personCustomFieldService.assertUniqueCustomFieldNotExistExcludingPersonId(
                                aProgramManagerId,
                                aPersonID,
                                aCommand.getCustomFieldId(),
                                aCommand.getCustomFieldValue());

                Person person = aPersonRepository.getPersonByPersonIDAndProgramManagerId(
                                aPersonID,
                                aProgramManagerId);

                CustomFieldChanged event = person.changeCustomField(
                                aCommand.getCustomFieldId(),
                                aCommand.getCustomFieldValue());

                aPersonRepository.save(person);

                aNotificationPublisher.publish(event, aCommand);
        }

        @Transactional
        public void updateCustomFields(ChangePersonCustomFieldsCommand aCommand) {
                ProgramManagerId aProgramManagerId = new ProgramManagerId(aCommand.programManagerId);

                Boolean isProgramManagerActive = programManagerService.isActive(aProgramManagerId);
                this.assertActive(
                                isProgramManagerActive,
                                DefinedErrorCodes.ErrorCodes.PM_NOT_ACTIVE.toString());

                PersonID aPersonID = new PersonID(aCommand.personId);
                Boolean personExists = aPersonRepository.existsByProgramManagerIdAndPersonId(
                                aProgramManagerId.id(),
                                aPersonID.id());
                this.assertElementExists(
                                personExists,
                                DefinedErrorCodes.ErrorCodes.PERSON_ID_NOT_EXISTS.toString());
                for (Map.Entry<String, Object> entry : aCommand.customFields.entrySet()) {
                        personCustomFieldService.assertCustomFieldValueValid(
                                        aProgramManagerId,
                                        entry.getKey(),
                                        entry.getValue());

                        personCustomFieldService.assertUniqueCustomFieldNotExistExcludingPersonId(
                                        aProgramManagerId,
                                        aPersonID,
                                        entry.getKey(),
                                        entry.getValue());
                }

                Person person = aPersonRepository.getPersonByPersonIDAndProgramManagerId(
                                aPersonID,
                                aProgramManagerId);

                List<DomainEvent> events = new ArrayList<>();
                for (Map.Entry<String, Object> entry : aCommand.customFields.entrySet()) {
                        events.add(person.changeCustomField(
                                        entry.getKey(),
                                        entry.getValue()));
                }

                aPersonRepository.save(person);

                aNotificationPublisher.publish(events, aCommand);
        }

        @Transactional
        public void updateContactInfo(ChangePersonContactInfoCommand aCommand) {

                ProgramManagerId aProgramManagerId = new ProgramManagerId(aCommand.programManagerId);

                Boolean isProgramManagerActive = programManagerService.isActive(aProgramManagerId);
                this.assertActive(
                                isProgramManagerActive,
                                DefinedErrorCodes.ErrorCodes.PM_NOT_ACTIVE.toString());

                PersonID aPersonID = new PersonID(aCommand.personId);
                Boolean personExists = aPersonRepository.existsByProgramManagerIdAndPersonId(
                                aProgramManagerId.id(),
                                aPersonID.id());
                this.assertElementExists(
                                personExists,
                                DefinedErrorCodes.ErrorCodes.PERSON_ID_NOT_EXISTS.toString());

                Person aPerson = aPersonRepository.getPersonByPersonIDAndProgramManagerId(
                                aPersonID,
                                aProgramManagerId);

                PostalAddress aPostalAddress = new PostalAddress(
                                aPerson.contactInformation().postalAddress().streetAddress(),
                                aCommand.addressCity,
                                aPerson.contactInformation().postalAddress().stateProvince(),
                                aCommand.addressPostalCode,
                                aPerson.contactInformation().postalAddress().countryCode());

                ContactInformation aContactInformationForAddress = aPerson
                                .contactInformation()
                                .changePostalAddress(aPostalAddress);

                this.assertElementNotExists(
                                aPerson.contactInformation().emailAddress().address().equals(aCommand.emailAddress),
                                DefinedErrorCodes.ErrorCodes.EMAIL_ADDRESS_ALREADY_EXIST.toString());

                EmailAddress anEmailAddress = new EmailAddress(aCommand.emailAddress);

                ContactInformation aContactInformationForEmail = aPerson
                                .contactInformation()
                                .changeEmailAddress(anEmailAddress);

                // save and publish

                PersonEmailAddressChanged personEmailAddressChangedentEvent = aPerson
                                .changeEmailAddress(aContactInformationForEmail);

                PersonPostalAddressChanged personPostalAddressChangedEvent = aPerson
                                .changePostalAddress(aContactInformationForAddress);

                aPersonRepository.save(aPerson);

                aNotificationPublisher.publish(personEmailAddressChangedentEvent, aCommand);

                aNotificationPublisher.publish(personPostalAddressChangedEvent, aCommand);

        }

        @Transactional
        public void updateSearchKey(ChangeSearchKeyCommand aCommand) {
                ProgramManagerId aProgramManagerId = new ProgramManagerId(
                                aCommand.getProgramManagerId());

                Boolean isProgramManagerActive = programManagerService.isActive(
                                aProgramManagerId);
                this.assertActive(
                                isProgramManagerActive,
                                DefinedErrorCodes.ErrorCodes.PM_NOT_ACTIVE.toString());

                PersonID aPersonID = new PersonID(aCommand.getPersonId());
                Boolean personExists = aPersonRepository.existsByProgramManagerIdAndPersonId(
                                aProgramManagerId.id(),
                                aPersonID.id());
                this.assertElementExists(
                                personExists,
                                DefinedErrorCodes.ErrorCodes.PERSON_ID_NOT_EXISTS.toString());
                CustomFieldId customFieldId = new CustomFieldId(
                                aCommand.getCustomFieldId());

                Map<String, Object> customFields = personCustomFieldService.findCustomFields(
                                aProgramManagerId,
                                aPersonID);

                Boolean customFieldExists = customFields.containsKey(
                                aCommand.getCustomFieldId());

                this.assertStateTrue(
                                customFieldExists,
                                DefinedErrorCodes.ErrorCodes.CUSTOM_FIELD_ID_NOT_EXISTS.toString());

                Boolean isValidDataType = customFieldServices.isDataTypeValid(
                                aProgramManagerId,
                                customFieldId);
                this.assertStateTrue(
                                isValidDataType,
                                DefinedErrorCodes.ErrorCodes.DATA_TYPE_NOT_SUPPORTED_FOR_SEARCHING.toString());

                Boolean isSearchable = customFieldServices.isSearchable(
                                aProgramManagerId,
                                aCommand.getCustomFieldId());

                this.assertStateTrue(
                                isSearchable,
                                DefinedErrorCodes.ErrorCodes.CUSTOM_FIELD_ID_NOT_SEARCHABLE.toString());

                String searchKey = customFieldServices.getSearchKeyString(
                                aProgramManagerId,
                                customFieldId);

                Person person = aPersonRepository.getPersonByPersonIDAndProgramManagerId(
                                aPersonID,
                                aProgramManagerId);

                SearchKeyChanged event = person.changeSearchkey(
                                searchKey,
                                aCommand.getUpdatedValue());
                aPersonRepository.save(person);

                aNotificationPublisher.publish(event, aCommand);
        }

        @Transactional
        public void changePersonGroup(ChangePersonGroupCommand aCommand) {
                ProgramManagerId programManagerId = new ProgramManagerId(
                                aCommand.getProgramManagerId());

                Boolean isProgramManagerActive = programManagerService.isActive(
                                programManagerId);
                this.assertActive(
                                isProgramManagerActive,
                                DefinedErrorCodes.ErrorCodes.PM_NOT_ACTIVE.toString());

                PersonID aPersonId = new PersonID(aCommand.getPersonId());

                Boolean personExists = aPersonRepository.existsByProgramManagerIdAndPersonId(
                                programManagerId.id(),
                                aPersonId.id());
                this.assertElementExists(
                                personExists,
                                DefinedErrorCodes.ErrorCodes.PERSON_ID_NOT_EXISTS.toString());

               personValidationService.assertPersonIsActive(aPersonId, programManagerId);

                GroupId groupId = new GroupId(aCommand.getPersonGroupId());

                Person aPerson = aPersonRepository.getPersonByPersonIDAndProgramManagerId(
                                aPersonId,
                                programManagerId);

                PersonGroupChanged event = aPerson.changeGroup(groupId);

                aPersonRepository.save(aPerson);
                aNotificationPublisher.publish(event, aCommand);
        }

        @Transactional
        public String getName(String pmId, String cifNumber) {
                ProgramManagerId programManagerId = new ProgramManagerId(pmId);
                Boolean isProgramManagerActive = programManagerService.isActive(
                                programManagerId);
                this.assertActive(
                                isProgramManagerActive,
                                DefinedErrorCodes.ErrorCodes.PM_NOT_ACTIVE.toString());
                Boolean cifNumberExist = aPersonRepository.existsByProgramManagerIdAndCifNumber(pmId, cifNumber);
                this.assertElementExists(
                                cifNumberExist,
                                DefinedErrorCodes.ErrorCodes.CIF_NUMBER_NOT_EXISTS.toString());
                Person person = aPersonRepository.findPersonByCifNumber(new CIFNumber(cifNumber), programManagerId);
                return person.name().firstName() + " " + person.name().lastName();
        }

        @Transactional
        public void updatePersonProfile(PersonProfileUpdateCommand aCommand) {

                ProgramManagerId programManagerId = new ProgramManagerId(aCommand.getProgramManagerId());

                this.assertActive(
                                programManagerService.isActive(programManagerId),
                                DefinedErrorCodes.ErrorCodes.PM_NOT_ACTIVE.toString());

                PersonID personID = new PersonID(aCommand.getPersonId());

                this.assertElementExists(
                                aPersonRepository.existsByProgramManagerIdAndPersonId(
                                                programManagerId.id(), personID.id()),
                                DefinedErrorCodes.ErrorCodes.PERSON_ID_NOT_EXISTS.toString());

                personValidationService.assertPersonIsActive(personID, programManagerId);

                Person person = aPersonRepository.getPersonByPersonIDAndProgramManagerId(
                                personID, programManagerId);

                PersonProfileUpdatedEvent event = personProfileService.updatePersonProfile(
                                person,
                                aCommand.getFirstName(),
                                aCommand.getLastName(),
                                aCommand.getEmailAddress(),
                                aCommand.getAddressStreetAddress(),
                                aCommand.getAddressCity(),
                                aCommand.getAddressStateProvince(),
                                aCommand.getAddressPostalCode(),
                                aCommand.getAddressCountryCode(),
                                aCommand.getMobileNumber(),
                                aCommand.getMobileCountryCode(),
                                aCommand.getSettlementAccountNo(),
                                aCommand.getSettlementAccountIfscCode());

                aPersonRepository.save(person);
                aNotificationPublisher.publish(event, aCommand);
        }

        @Transactional(readOnly = true)
        public Boolean isActiveByMobileAndProgramManager(String aMobileNumber, String aProgramManagerId) {
                MobileNumber mobileNumber = new MobileNumber(aMobileNumber, "91");
                ProgramManagerId programManagerId = new ProgramManagerId(aProgramManagerId);
                
                Boolean personExists = aPersonRepository.existsBymobileNumberAndProgramManagerId(
                    mobileNumber,
                    programManagerId
                );
                this.assertElementExists(
                        personExists,
                        DefinedErrorCodes.ErrorCodes.PERSON_NOT_EXISTS.toString()
                    );
                
                Person person = aPersonRepository.findByMobileNumberAndProgramManagerId(
                    mobileNumber,
                    programManagerId
                );
                
                return person != null && person.currentStatus() != null && person.currentStatus().isActive();
        }

        @Transactional(readOnly = true)
        public String getCifNumberByMobileAndProgramManager(String aMobile, String aProgramManagerId) {
                MobileNumber mobileNumber = new MobileNumber(aMobile, "91");
                ProgramManagerId programManagerId = new ProgramManagerId(aProgramManagerId);

                Boolean isProgramManagerActive = programManagerService.isActive(programManagerId);
                this.assertActive(
                        isProgramManagerActive,
                        DefinedErrorCodes.ErrorCodes.PM_NOT_ACTIVE.toString()
                    );

                Boolean personExists = aPersonRepository.existsBymobileNumberAndProgramManagerId(
                        mobileNumber,
                        programManagerId
                    );
                this.assertElementExists(
                        personExists,
                        DefinedErrorCodes.ErrorCodes.PERSON_NOT_EXISTS_MOBILE.toString()
                    );

                Person person = aPersonRepository.findByMobileNumberAndProgramManagerId(
                        mobileNumber,
                        programManagerId
                    );

                return person.cifNumber().id();
        }

}
