package com.integra.customermgmt.domain.model.KYC.CustomFields.ProgramManager;

import com.integra.customermgmt.domain.model.KYC.CustomFields.CustomFieldId;
import com.integra.customermgmt.domain.model.ProgramManagerId;
import java.util.Optional;
import java.util.Set;

/**
 * ProgramManagerCustomFieldRepository
 */
public interface ProgramManagerCustomFieldRepository {
    public void save(ProgramManagerCustomField customField);

    public Boolean existsByIdAndProgramManagerId(
        CustomFieldId customFieldId,
        ProgramManagerId programManagerId
    );

    public ProgramManagerCustomField findByIdAndProgramManagerId(
        CustomFieldId customFieldId,
        ProgramManagerId programManagerId
    );

    public Set<ProgramManagerCustomField> findByProgramManagerId(
        ProgramManagerId programManagerId
    );
}
