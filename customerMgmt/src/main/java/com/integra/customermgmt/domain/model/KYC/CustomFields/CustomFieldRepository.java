package com.integra.customermgmt.domain.model.KYC.CustomFields;

import java.util.Set;

/**
 * CustomFieldRepository
 */
public interface CustomFieldRepository {
    public void save(CustomField customField);

    public Boolean existsById(CustomFieldId customFieldId);

    public CustomField findById(CustomFieldId customFieldId);

    public Set<CustomField> findAll();
}
