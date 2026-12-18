package com.integra.programMngrMgmt.application;

import com.integra.common.AssertionConcern;
import com.integra.common.domain.model.ResultWithDomainEvent;
import com.integra.common.notification.NotificationPublisher;
import com.integra.programMngrMgmt.application.command.ActivateProgramMngrCommand;
import com.integra.programMngrMgmt.application.command.AddProgramManagerCommand;
import com.integra.programMngrMgmt.application.command.DeactivateProgramMngrCommand;
import com.integra.programMngrMgmt.application.command.SuspendProgramMngrcommand;
import com.integra.programMngrMgmt.domain.model.CustomerMgmtService;
import com.integra.programMngrMgmt.domain.model.IAMService;
import com.integra.programMngrMgmt.domain.model.ProgramManager.ProgramManager;
import com.integra.programMngrMgmt.domain.model.ProgramManager.ProgramManagerActivated;
import com.integra.programMngrMgmt.domain.model.ProgramManager.ProgramManagerAdded;
import com.integra.programMngrMgmt.domain.model.ProgramManager.ProgramManagerDeactivated;
import com.integra.programMngrMgmt.domain.model.ProgramManager.ProgramManagerId;
import com.integra.programMngrMgmt.domain.model.ProgramManager.ProgramManagerRepository;
import com.integra.programMngrMgmt.domain.model.ProgramManager.ProgramManagerSuspended;
import com.integra.programMngrMgmt.domain.model.WalletComplianceService;
import com.integra.programMngrMgmt.infrastructure.exceptionHandler.DefinedErrorCodes;
import org.springframework.transaction.annotation.Transactional;

/**
 * ProgramManagerApplicationServices
 */
public class ProgramManagerApplicationServices extends AssertionConcern {

    private ProgramManagerRepository programManagerRepository;
    private WalletComplianceService walletComplianceService;
    private IAMService iamService;
    private CustomerMgmtService customerMgmtService;
    private NotificationPublisher notificationPublisher;

    public ProgramManagerApplicationServices(
        ProgramManagerRepository programManagerRepository,
        WalletComplianceService walletComplianceService,
        IAMService iamService,
        CustomerMgmtService customerMgmtService,
        NotificationPublisher notificationPublisher
    ) {
        this.programManagerRepository = programManagerRepository;
        this.walletComplianceService = walletComplianceService;
        this.iamService = iamService;
        this.customerMgmtService = customerMgmtService;
        this.notificationPublisher = notificationPublisher;
    }

    @Transactional
    public void addProgramManager(AddProgramManagerCommand aCommand) {
        Boolean regAuthFullKycLimitsExists =
            walletComplianceService.regulatoryAuthorityFullKycExists();
        this.assertElementExists(
                regAuthFullKycLimitsExists,
                DefinedErrorCodes.ErrorCodes.REG_AUTH_FULL_KYC_LIMITS_NOT_DECLARED.toString()
            );

        Boolean issuerFullKycLimitsExists =
            walletComplianceService.issuerFullKycExists();
        this.assertElementExists(
                issuerFullKycLimitsExists,
                DefinedErrorCodes.ErrorCodes.ISSUER_FULL_KYC_LIMITS_NOT_DECLARED.toString()
            );

        Boolean regAuthMinimalKycLimitsExists =
            walletComplianceService.regulatoryAuthorityMinimalKycExists();
        this.assertElementExists(
                regAuthMinimalKycLimitsExists,
                DefinedErrorCodes.ErrorCodes.REG_AUTH_MIN_KYC_LIMITS_NOT_DECLARED.toString()
            );

        Boolean issuerMinimalKycExists =
            walletComplianceService.issuerMinimalKycExists();
        this.assertElementExists(
                issuerMinimalKycExists,
                DefinedErrorCodes.ErrorCodes.ISSUER_MIN_KYC_LIMITS_NOT_DECLARED.toString()
            );

        Boolean regAuthNoKycLimitsExists =
            walletComplianceService.regulatoryAuthorityNoKycExists();
        this.assertElementExists(
                regAuthNoKycLimitsExists,
                DefinedErrorCodes.ErrorCodes.REG_AUTH_NO_KYC_LIMITS_NOT_DECLARED.toString()
            );

        Boolean issuerNoKycLimitsExists =
            walletComplianceService.issuerNoKycExists();
        this.assertElementExists(
                issuerNoKycLimitsExists,
                DefinedErrorCodes.ErrorCodes.ISSUER_NO_KYC_LIMITS_NOT_DECLARED.toString()
            );

        Boolean regAuthFullKycVelocityExists =
            walletComplianceService.regulatoryAuthorityFullKycWalletVelocityExists();

        this.assertElementExists(
                regAuthFullKycVelocityExists,
                DefinedErrorCodes.ErrorCodes.REG_AUTH_FULL_KYC_VELOCITY_NOT_DECLARED.toString()
            );

        Boolean issuerFullKycVelocityExists =
            walletComplianceService.issuerFullKycWalletVelocityExists();

        this.assertElementExists(
                issuerFullKycVelocityExists,
                DefinedErrorCodes.ErrorCodes.ISSUER_FULL_KYC_VELOCITY_NOT_DECLARED.toString()
            );

        Boolean regAuthMinimalKycVelocityExists =
            walletComplianceService.regulatoryAuthorityMinimalKycWalletVelocityExists();
        this.assertElementExists(
                regAuthMinimalKycVelocityExists,
                DefinedErrorCodes.ErrorCodes.REG_AUTH_MIN_KYC_VELOCITY_NOT_DECLARED.toString()
            );

        Boolean issuerMinimalKycVelocityExists =
            walletComplianceService.issuerMinimalKycWalletVelocityExists();
        this.assertElementExists(
                issuerMinimalKycVelocityExists,
                DefinedErrorCodes.ErrorCodes.ISSUER_MIN_KYC_VELOCITY_NOT_DECLARED.toString()
            );

        Boolean regAuthNoKycVelocityExists =
            walletComplianceService.regulatoryAuthorityNoKycWalletVelocityExists();
        this.assertElementExists(
                regAuthNoKycVelocityExists,
                DefinedErrorCodes.ErrorCodes.REG_AUTH_NO_KYC_VELOCITY_NOT_DECLARED.toString()
            );

        Boolean issuerNoKycVelocityExists =
            walletComplianceService.issuerNoKycWalletVelocityExists();
        this.assertElementExists(
                issuerNoKycVelocityExists,
                DefinedErrorCodes.ErrorCodes.ISSUER_NO_KYC_VELOCITY_NOT_DECLARED.toString()
            );

        Boolean isDomainConfigPresent =
            customerMgmtService.isDomainConfigurationPresent();
        this.assertElementExists(
                isDomainConfigPresent,
                DefinedErrorCodes.ErrorCodes.CUST_MGMT_DOMAIN_CONFIG_NOT_EXISTS.toString()
            );

        Boolean isIAMDomainConfigPresent =
            iamService.isDomainConfigurationPresent();
        this.assertElementExists(
                isIAMDomainConfigPresent,
                DefinedErrorCodes.ErrorCodes.IAM_DOMAIN_CONFIG_NOT_EXISTS.toString()
            );

        ProgramManagerId aProgramManagerId = new ProgramManagerId(
            aCommand.getProgramManagerId()
        );
        Boolean programMngrExists = programManagerRepository.existsById(
            aProgramManagerId
        );
        this.assertElementNotExists(
                programMngrExists,
                DefinedErrorCodes.ErrorCodes.PM_ALREADY_EXISTS.toString()
            );

        ResultWithDomainEvent<ProgramManager, ProgramManagerAdded> rwe =
            ProgramManager.add(
                aProgramManagerId,
                aCommand.getProgramManagerName()
            );

        programManagerRepository.save(rwe.result);
        notificationPublisher.publish(rwe.event, aCommand);
    }

    @Transactional
    public void activateProgramManager(ActivateProgramMngrCommand aCommand) {
        ProgramManagerId aProgramManagerId = new ProgramManagerId(
            aCommand.getProgramManagerId()
        );
        Boolean programMngrExists = programManagerRepository.existsById(
            aProgramManagerId
        );
        this.assertElementExists(
                programMngrExists,
                DefinedErrorCodes.ErrorCodes.PM_NOT_EXISTS.toString()
            );

        ProgramManager aProgramManager =
            this.programManagerRepository.programManagerOfId(aProgramManagerId);

        ProgramManagerActivated event = aProgramManager.activate();

        this.programManagerRepository.save(aProgramManager);

        notificationPublisher.publish(event, aCommand);
    }

    @Transactional
    public void deactivateProgramManager(
        DeactivateProgramMngrCommand aCommand
    ) {
        ProgramManagerId aProgramManagerId = new ProgramManagerId(
            aCommand.getProgramManagerId()
        );
        Boolean programMngrExists = programManagerRepository.existsById(
            aProgramManagerId
        );
        this.assertElementExists(
                programMngrExists,
                DefinedErrorCodes.ErrorCodes.PM_NOT_EXISTS.toString()
            );

        ProgramManager aProgramManager =
            this.programManagerRepository.programManagerOfId(aProgramManagerId);

        ProgramManagerDeactivated event = aProgramManager.deactivate();

        this.programManagerRepository.save(aProgramManager);

        notificationPublisher.publish(event, aCommand);
    }

    @Transactional
    public void suspendProgramManager(SuspendProgramMngrcommand aCommand) {
        ProgramManagerId aProgramManagerId = new ProgramManagerId(
            aCommand.getProgramManagerId()
        );
        Boolean programMngrExists = programManagerRepository.existsById(
            aProgramManagerId
        );
        this.assertElementExists(
                programMngrExists,
                DefinedErrorCodes.ErrorCodes.PM_NOT_EXISTS.toString()
            );

        ProgramManager aProgramManager =
            this.programManagerRepository.programManagerOfId(aProgramManagerId);

        ProgramManagerSuspended event = aProgramManager.suspend();

        this.programManagerRepository.save(aProgramManager);

        notificationPublisher.publish(event, aCommand);
    }

    @Transactional
    public Boolean isProgramManagerActive(String programManagerId) {
        ProgramManagerId aProgramManagerId = new ProgramManagerId(
            programManagerId
        );
        Boolean programMngrExists = programManagerRepository.existsById(
            aProgramManagerId
        );
        this.assertElementExists(
                programMngrExists,
                DefinedErrorCodes.ErrorCodes.PM_NOT_EXISTS.toString()
            );

        ProgramManager aProgramManager =
            this.programManagerRepository.programManagerOfId(aProgramManagerId);
        return aProgramManager.isActive();
    }

    @Transactional
    public Boolean isProgramManagerExists(String programManagerId) {
        ProgramManagerId aProgramManagerId = new ProgramManagerId(
            programManagerId
        );
        return programManagerRepository.existsById(
            aProgramManagerId
        );
    }
}
