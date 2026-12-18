package com.integra.customermgmt.application.KYC.Merchant;

import com.integra.common.AssertionConcern;
import com.integra.common.domain.model.ResultWithDomainEvent;
import com.integra.common.notification.NotificationPublisher;
import com.integra.customermgmt.application.KYC.Merchant.command.AddMerchantCommand;
import com.integra.customermgmt.application.KYC.Merchant.command.ChangeMerchantEmailAddressCommand;
import com.integra.customermgmt.application.KYC.Merchant.command.ChangeMerchantNameCommand;
import com.integra.customermgmt.application.KYC.Merchant.command.ChangeMerchantPostalAddressCommand;
import com.integra.customermgmt.application.KYC.Merchant.command.ChangeMerchantSettlementAccountCommand;
import com.integra.customermgmt.application.KYC.Merchant.command.RegisterMerchantCommand;
import com.integra.customermgmt.application.KYC.Merchant.query.MerchantMobileNumberDTO;
import com.integra.customermgmt.domain.model.Customer.CIFNumber;
import com.integra.customermgmt.domain.model.KYC.Account;
import com.integra.customermgmt.domain.model.KYC.ContactInformation;
import com.integra.customermgmt.domain.model.KYC.EmailAddress;
import com.integra.customermgmt.domain.model.KYC.Merchant.Merchant;
import com.integra.customermgmt.domain.model.KYC.Merchant.MerchantAdded;
import com.integra.customermgmt.domain.model.KYC.Merchant.MerchantContactInformationChanged;
import com.integra.customermgmt.domain.model.KYC.Merchant.MerchantId;
import com.integra.customermgmt.domain.model.KYC.Merchant.MerchantNameChanged;
import com.integra.customermgmt.domain.model.KYC.Merchant.MerchantRegistered;
import com.integra.customermgmt.domain.model.KYC.Merchant.MerchantRepository;
import com.integra.customermgmt.domain.model.KYC.Merchant.MerchantSettlementAccountChanged;
import com.integra.customermgmt.domain.model.KYC.MobileNumber;
import com.integra.customermgmt.domain.model.KYC.PostalAddress;
import com.integra.customermgmt.domain.model.ProgramManagerId;
import com.integra.customermgmt.domain.model.ProgramManagerService;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;
import java.util.UUID;
import org.springframework.transaction.annotation.Transactional;

/**
 * MerchantApplicationServices
 */
public class MerchantApplicationServices extends AssertionConcern {

    private NotificationPublisher aNotificationPublisher;
    private MerchantRepository aMerchantRepository;
    private ProgramManagerService programManagerService;

    public MerchantApplicationServices(
        MerchantRepository aMerchantRepository,
        ProgramManagerService programManagerService,
        NotificationPublisher aNotificationPublisher
    ) {
        this.aMerchantRepository = aMerchantRepository;
        this.programManagerService = programManagerService;
        this.aNotificationPublisher = aNotificationPublisher;
    }

    @Transactional
    public void registerMerchant(RegisterMerchantCommand aCommand) {
        ProgramManagerId programManagerId = new ProgramManagerId(
            aCommand.getProgramManagerId()
        );
        Boolean isProgramManagerActive = programManagerService.isActive(
            programManagerId
        );
        this.assertActive(
                isProgramManagerActive,
                DefinedErrorCodes.ErrorCodes.PM_NOT_ACTIVE.toString()
            );

        MerchantId aMerchantId = new MerchantId(
            aCommand.getMobileCountryCode() + aCommand.getMobileNumber()
        );
        Boolean merchantExists = aMerchantRepository.existsById(aMerchantId);
        this.assertElementNotExists(
                merchantExists,
                DefinedErrorCodes.ErrorCodes.MERCHANT_ALREADY_REGISTERED.toString()
            );

        MobileNumber aMobileNumber = new MobileNumber(
            aCommand.getMobileNumber(),
            aCommand.getMobileCountryCode()
        );
        EmailAddress anEmailAddress = new EmailAddress(
            aCommand.getEmailAddress()
        );

        PostalAddress aPostalAddress = new PostalAddress(
            aCommand.getAddressStreetAddress(),
            aCommand.getAddressCity(),
            aCommand.getAddressStateProvince(),
            aCommand.getAddressPostalCode(),
            aCommand.getAddressCountryCode()
        );

        ContactInformation aContactInformation = new ContactInformation(
            anEmailAddress,
            aPostalAddress,
            aMobileNumber
        );
        ProgramManagerId aProgramManagerId = new ProgramManagerId(
            aCommand.getProgramManagerId()
        );

        Account aSettlementAccount = new Account(
            aCommand.getMerchantSettlementAccountNo(),
            aCommand.getMerchantSettlementIfscCode()
        );

        ResultWithDomainEvent<Merchant, MerchantRegistered> rwe =
            Merchant.register(
                aMerchantId,
                aSettlementAccount,
                aCommand.getMerchantName(),
                aContactInformation,
                aProgramManagerId
            );

        aMerchantRepository.save(rwe.result);

        aNotificationPublisher.publish(rwe.event, aCommand);
    }

    @Transactional
    public void add(AddMerchantCommand aCommand) {
        MerchantId aMerchantId = new MerchantId(aCommand.getMerchantId());
        Boolean merchantExists = merchantExists(aMerchantId);
        this.assertArgumentTrue(
                merchantExists,
                DefinedErrorCodes.ErrorCodes.MERCHANT_DO_NOT_EXISTS.toString()
            );

        Merchant aMerchant = aMerchantRepository.merchantOfId(aMerchantId);

        CIFNumber cifNumber = new CIFNumber(UUID.randomUUID().toString());
        MerchantAdded event = aMerchant.add(cifNumber);

        aMerchantRepository.save(aMerchant);

        aNotificationPublisher.publish(event, aCommand);
    }

    @Transactional
    public void changePostalAddress(
        ChangeMerchantPostalAddressCommand aCommand
    ) {
        MerchantId aMerchantId = new MerchantId(aCommand.getMerchantId());
        Boolean merchantExists = merchantExists(aMerchantId);
        this.assertElementExists(
                merchantExists,
                DefinedErrorCodes.ErrorCodes.MERCHANT_DO_NOT_EXISTS.toString()
            );

        PostalAddress aPostalAddress = new PostalAddress(
            aCommand.getAddressStreetAddress(),
            aCommand.getAddressCity(),
            aCommand.getAddressStateProvince(),
            aCommand.getAddressPostalCode(),
            aCommand.getAddressCountryCode()
        );

        Merchant aMerchant = aMerchantRepository.merchantOfId(aMerchantId);

        ContactInformation aContactInformation = aMerchant
            .contactInformation()
            .changePostalAddress(aPostalAddress);

        MerchantContactInformationChanged event =
            aMerchant.changeContactInformation(aContactInformation);

        aMerchantRepository.save(aMerchant);

        aNotificationPublisher.publish(event, aCommand);
    }

    @Transactional
    public void changeFullName(ChangeMerchantNameCommand aCommand) {
        MerchantId aMerchantId = new MerchantId(aCommand.getMerchanId());
        Boolean merchantExists = merchantExists(aMerchantId);
        this.assertElementExists(
                merchantExists,
                DefinedErrorCodes.ErrorCodes.MERCHANT_DO_NOT_EXISTS.toString()
            );

        Merchant aMerchant = aMerchantRepository.merchantOfId(aMerchantId);

        MerchantNameChanged event = aMerchant.changeName(aCommand.getName());

        aMerchantRepository.save(aMerchant);

        aNotificationPublisher.publish(event, aCommand);
    }

    @Transactional
    public void changeEmailAddress(ChangeMerchantEmailAddressCommand aCommand) {
        MerchantId aMerchantId = new MerchantId(aCommand.getMerchantId());
        Boolean merchantExists = merchantExists(aMerchantId);
        this.assertElementExists(
                merchantExists,
                DefinedErrorCodes.ErrorCodes.MERCHANT_DO_NOT_EXISTS.toString()
            );

        EmailAddress anEmailAddress = new EmailAddress(
            aCommand.getEmailAddress()
        );

        Merchant aMerchant = aMerchantRepository.merchantOfId(aMerchantId);

        ContactInformation aContactInformation = aMerchant
            .contactInformation()
            .changeEmailAddress(anEmailAddress);

        MerchantContactInformationChanged event =
            aMerchant.changeContactInformation(aContactInformation);

        aMerchantRepository.save(aMerchant);

        aNotificationPublisher.publish(event, aCommand);
    }

    @Transactional
    public void changeSettlementAccount(
        ChangeMerchantSettlementAccountCommand aCommand
    ) {
        MerchantId aMerchantId = new MerchantId(aCommand.getMerchantId());
        Boolean merchantExists = merchantExists(aMerchantId);
        this.assertElementExists(
                merchantExists,
                DefinedErrorCodes.ErrorCodes.MERCHANT_DO_NOT_EXISTS.toString()
            );

        Account aSettlementAccount = new Account(
            aCommand.getAccountNumber(),
            aCommand.getAccountIfsc()
        );

        Merchant aMerchant = aMerchantRepository.merchantOfId(aMerchantId);

        MerchantSettlementAccountChanged event =
            aMerchant.changeSettlementAccount(aSettlementAccount);

        aMerchantRepository.save(aMerchant);

        aNotificationPublisher.publish(event, aCommand);
    }

    @Transactional
    public MerchantMobileNumberDTO getMerchantMobileNumber(String merchantId) {
        Merchant merchant = aMerchantRepository.merchantOfId(
            new MerchantId(merchantId)
        );

        MerchantMobileNumberDTO mobileNumberDTO = new MerchantMobileNumberDTO(
            merchant.contactInformation().mobileNumber().number(),
            merchant.contactInformation().mobileNumber().countryCode()
        );

        return mobileNumberDTO;
    }

    private Boolean merchantExists(MerchantId aMerchantId) {
        Boolean merchantExists = aMerchantRepository.existsById(aMerchantId);
        return merchantExists;
    }
}
