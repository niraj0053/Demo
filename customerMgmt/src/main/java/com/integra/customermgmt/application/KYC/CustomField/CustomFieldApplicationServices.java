package com.integra.customermgmt.application.KYC.CustomField;

import com.integra.common.AssertionConcern;
import com.integra.common.domain.model.DomainEvent;
import com.integra.common.domain.model.ResultWithDomainEvent;
import com.integra.common.notification.NotificationPublisher;
import com.integra.customermgmt.application.KYC.CustomField.command.CreateCustomFieldCommand;
import com.integra.customermgmt.domain.model.KYC.CustomFieldServices;
import com.integra.customermgmt.domain.model.KYC.CustomFields.CustomField;
import com.integra.customermgmt.domain.model.KYC.CustomFields.CustomFieldId;
import com.integra.customermgmt.domain.model.KYC.CustomFields.CustomFieldRepository;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;
import org.springframework.transaction.annotation.Transactional;

/**
 * CustomFieldApplicationServices
 */
public class CustomFieldApplicationServices extends AssertionConcern {

    private NotificationPublisher notificationPublisher;
    private CustomFieldRepository customFieldRepository;
    private CustomFieldServices customFieldServices;

    public CustomFieldApplicationServices(
        CustomFieldRepository customFieldRepository,
        NotificationPublisher notificationPublisher,
        CustomFieldServices customFieldServices
    ) {
        this.customFieldRepository = customFieldRepository;
        this.notificationPublisher = notificationPublisher;
        this.customFieldServices = customFieldServices;
    }

    @Transactional
    public void create(CreateCustomFieldCommand command) {
        CustomFieldId customFieldId = new CustomFieldId(command.customFieldId);
        Boolean customFieldExists = customFieldRepository.existsById(
            customFieldId
        );
        this.assertElementNotExists(
                customFieldExists,
                DefinedErrorCodes.ErrorCodes.CUSTOM_FIELD_ALREADY_EXISTS.toString()
            );

        Boolean isValidDataType = customFieldServices.validateDataType(
                command.customFieldDataType);
                
        this.assertStateTrue(
                isValidDataType,
                DefinedErrorCodes.ErrorCodes.INVALID_CUSTOM_FIELD_DATA_TYPE.toString());

        ResultWithDomainEvent<CustomField, DomainEvent> rwe =
            CustomField.create(
                customFieldId,
                command.customFieldDataType,
                command.customFieldName,
                command.customFieldDescription,
                command.isSearchable,
                command.isUnique,
                command.searchScope
            );

        this.customFieldRepository.save(rwe.result);
        this.notificationPublisher.publish(rwe.event, command);
    }

    @Transactional
    public boolean isExists(String customFieldId) {
        CustomFieldId aCustomeFieldId = new CustomFieldId(customFieldId);

        Boolean customFieldIdExists = customFieldRepository.existsById(
            aCustomeFieldId
        );

        return customFieldIdExists;
    }
}
