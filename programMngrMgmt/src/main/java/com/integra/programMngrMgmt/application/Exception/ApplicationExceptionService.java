package com.integra.programMngrMgmt.application.Exception;

import com.integra.common.AssertionConcern;
import com.integra.common.application.ReslutWithApplicationExceptionEvent;
import com.integra.common.infrastrure.exception.ApplicationException;
import com.integra.common.infrastrure.exception.ApplicationExceptionChanged;
import com.integra.common.infrastrure.exception.ApplicationExceptionRepository;
import com.integra.common.notification.ApplicationExceptionNotificationPublisher;
import com.integra.programMngrMgmt.application.Exception.command.AddApplicationExceptionCommand;
import com.integra.programMngrMgmt.application.Exception.command.ChangeApplicationExceptionCommand;
import com.integra.programMngrMgmt.infrastructure.exceptionHandler.DefinedErrorCodes;
import org.springframework.stereotype.Service;

@Service
public class ApplicationExceptionService extends AssertionConcern {

    private ApplicationExceptionRepository exceptionRepository;
    private ApplicationExceptionNotificationPublisher applicationExceptionNotificationPublisher;

    public ApplicationExceptionService(
        ApplicationExceptionRepository exceptionRepository,
        ApplicationExceptionNotificationPublisher applicationExceptionNotificationPublisher
    ) {
        super();
        this.exceptionRepository = exceptionRepository;
        this.applicationExceptionNotificationPublisher =
            applicationExceptionNotificationPublisher;
    }

    public void add(AddApplicationExceptionCommand command) {
        Boolean definedErrorCodeExists =
            exceptionRepository.existsByDefinedErrorCode(
                command.definedErrorCode
            );
        this.assertElementNotExists(
                definedErrorCodeExists,
                DefinedErrorCodes.ErrorCodes.ERR_ALREADY_DEFINED.toString()
            );

        ApplicationException applicationException = ApplicationException.add(
            this.getClass().getName(),
            command.definedErrorCode,
            command.httpStatusCode,
            command.errorCode,
            command.errorMessage,
            command.debugMessage
        );

        this.exceptionRepository.save(applicationException);
    }

    public void changeException(ChangeApplicationExceptionCommand command) {
        Boolean definedErrorCodeExists =
            exceptionRepository.existsByDefinedErrorCode(
                command.definedErrorCode
            );
        this.assertElementExists(
                definedErrorCodeExists,
                DefinedErrorCodes.ErrorCodes.ERR_CODE_DO_NOT_EXISTS.toString()
            );

        ApplicationException exception =
            exceptionRepository.findByDefinedErrorCode(
                command.definedErrorCode
            );

        ReslutWithApplicationExceptionEvent<
            ApplicationException,
            ApplicationExceptionChanged
        > rwe = exception.change(
            this.getClass().getName(),
            exception.defineErrorCode(),
            command.httpStatusCode,
            command.errorCode,
            command.errorMessage,
            command.debugMessage
        );

        this.exceptionRepository.save(rwe.result);
        this.applicationExceptionNotificationPublisher.publish(
                rwe.event,
                command
            );
    }
}
