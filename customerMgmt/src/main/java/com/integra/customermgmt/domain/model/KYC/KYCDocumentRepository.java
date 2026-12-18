package com.integra.customermgmt.domain.model.KYC;

import com.integra.customermgmt.domain.model.KYC.Person.PersonID;
import com.integra.customermgmt.domain.model.ProgramManagerId;

/**
 * KYCDocumentRepository
 */
public interface KYCDocumentRepository {
    public KYCDocument findKYCDocumentByPersonIdAndProgramManagerId(
        PersonID aPersonId,
        ProgramManagerId programManagerId
    );

    public void save(KYCDocument aKycDocument);
}
