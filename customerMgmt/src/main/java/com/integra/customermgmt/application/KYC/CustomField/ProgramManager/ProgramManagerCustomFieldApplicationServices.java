package com.integra.customermgmt.application.KYC.CustomField.ProgramManager;

import com.integra.common.AssertionConcern;
import com.integra.common.domain.model.DomainEvent;
import com.integra.common.domain.model.ResultWithDomainEvent;
import com.integra.common.notification.NotificationPublisher;
import com.integra.customermgmt.application.KYC.CustomField.ProgramManager.command.CreateProgramManagerCustomFieldCommand;
import com.integra.customermgmt.domain.model.KYC.CustomFieldServices;
import com.integra.customermgmt.domain.model.KYC.CustomFields.CustomField;
import com.integra.customermgmt.domain.model.KYC.CustomFields.CustomFieldId;
import com.integra.customermgmt.domain.model.KYC.CustomFields.CustomFieldRepository;
import com.integra.customermgmt.domain.model.KYC.CustomFields.ProgramManager.ProgramManagerCustomField;
import com.integra.customermgmt.domain.model.KYC.CustomFields.ProgramManager.ProgramManagerCustomFieldRepository;
import com.integra.customermgmt.domain.model.ProgramManagerId;
import com.integra.customermgmt.domain.model.ProgramManagerService;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;
import java.util.Set;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * ProgramManagerCustomFieldApplicationServices
 */
public class ProgramManagerCustomFieldApplicationServices
        extends AssertionConcern {

    private ProgramManagerCustomFieldRepository programManagerCustomFieldRepository;
    private CustomFieldRepository customFieldRepository;
    private NotificationPublisher notificationPublisher;
    private ProgramManagerService programManagerService;
    private CustomFieldServices customFieldServices;

    public ProgramManagerCustomFieldApplicationServices(
            ProgramManagerService programManagerService,
            ProgramManagerCustomFieldRepository programManagerCustomFieldRepository,
            CustomFieldRepository customFieldRepository,
            CustomFieldServices customFieldServices,
            NotificationPublisher notificationPublisher) {
        this.programManagerService = programManagerService;
        this.programManagerCustomFieldRepository = programManagerCustomFieldRepository;
        this.customFieldRepository = customFieldRepository;
        this.customFieldServices = customFieldServices;
        this.notificationPublisher = notificationPublisher;
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void create(CreateProgramManagerCustomFieldCommand command) {
        ProgramManagerId programManagerId = new ProgramManagerId(
                command.programManagerId);
        Boolean isProgramManagerActive = programManagerService.isActive(
                programManagerId);
        this.assertActive(
                isProgramManagerActive,
                DefinedErrorCodes.ErrorCodes.PM_NOT_ACTIVE.toString());

        CustomFieldId customFieldId = new CustomFieldId(command.customFieldId);
        Boolean customFieldExists = programManagerCustomFieldRepository.existsByIdAndProgramManagerId(
                customFieldId,
                programManagerId);
        this.assertElementNotExists(
                customFieldExists,
                DefinedErrorCodes.ErrorCodes.CUSTOM_FIELD_ALREADY_EXISTS.toString());

        Boolean isValidDataType = customFieldServices.validateDataType(
                command.customFieldDataType);
                
        this.assertStateTrue(
                isValidDataType,
                DefinedErrorCodes.ErrorCodes.INVALID_CUSTOM_FIELD_DATA_TYPE.toString());

        Set<String> mappedSearchKeys = customFieldServices.getListOfAllMappedSearchKeys(programManagerId);

        ResultWithDomainEvent<ProgramManagerCustomField, DomainEvent> rwe = ProgramManagerCustomField.create(
                programManagerId,
                customFieldId,
                command.customFieldDataType,
                command.customFieldName,
                command.customFieldDescription,
                command.isSearchable,
                command.isUnique,
                command.searchScope,
                mappedSearchKeys);

        this.programManagerCustomFieldRepository.save(rwe.result);
        this.notificationPublisher.publish(rwe.event, command);
    }

    @Transactional
    public void addCustomField(CreateProgramManagerCustomFieldCommand command) {
        Set<CustomField> customFields = customFieldRepository.findAll();
        if (customFields.isEmpty()) {
            return;
        }

        for (CustomField customField : customFields) {
            command.customFieldId = customField.customFieldId().id();
            command.customFieldDataType = customField.dataType().name();
            command.customFieldName = customField.name();
            command.customFieldDescription = customField.description();
            command.isSearchable = customField.isSearchable();
            command.isUnique = customField.isUnique();
            command.searchScope = customField.searchScope().name();
            create(command);
        }
    }
}
