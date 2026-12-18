package com.integra.customermgmt.domain.model.KYC;

import com.integra.common.domain.model.Entity;
import com.integra.common.domain.model.ResultWithDomainEvent;
import com.integra.customermgmt.domain.model.KYC.Person.PersonID;
import com.integra.customermgmt.domain.model.ProgramManagerId;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;
import lombok.ToString;

/**
 * KYC
 */
@ToString
public class KYCDocument extends Entity {

    private ProgramManagerId programManagerId;

    private PersonID personID;
    private KYCID kycid;
    private String kycType;
    private String kycStatus;
    private OfficallyValidDocument officallyValidDocument;
    private FullKycData fullKycData;
    private NoKycData noKycData;

    protected KYCDocument() {
        super();
    }

    protected KYCDocument(
        PersonID aPersonID,
        KYCID aKycid,
        ProgramManagerId aProgramManagerId
    ) {
        this();
        this.setPersonID(aPersonID);
        this.setProgramManagerId(aProgramManagerId);
        this.setKycid(aKycid);
    }

    public static ResultWithDomainEvent<KYCDocument, KycDocumentCreated> create(
        PersonID aPersonID,
        KYCID aKycid,
        ProgramManagerId aProgramManagerId
    ) {
        KYCDocument kycDocument = new KYCDocument(
            aPersonID,
            aKycid,
            aProgramManagerId
        );
        return new ResultWithDomainEvent<KYCDocument, KycDocumentCreated>(
            kycDocument,
            new KycDocumentCreated(kycDocument)
        );
    }

    public PersonID personID() {
        return personID;
    }

    private void setPersonID(PersonID aPersonID) {
        this.assertArgumentNotNull(
                aPersonID,
                DefinedErrorCodes.ErrorCodes.PERSON_ID_REQUIRED.toString()
            );
        this.personID = aPersonID;
    }

    public ProgramManagerId programManagerId() {
        return this.programManagerId;
    }

    public String assignTypeToMinimumKYC() {
        return kycType = "MINIMAL_KYC";
    }

    public void assignTypeToFullKYC() {
        this.kycType = "FULL_KYC";
    }

    public String assignTypeToNoKYC() {
        return kycType = "NO_KYC";
    }

    public String kycType() {
        return this.kycType;
    }

    public void changeKycStatusToPending() {
        this.kycStatus = "PENDING";
    }

    public StatusChangedToSuccess changeKycStatusToSuccess() {
        this.kycStatus = "SUCCESS";
        return new StatusChangedToSuccess(
            new KYCDocument(this.personID, this.kycid, this.programManagerId)
        );
    }

    public void changeKycStatusToFailure() {
        this.kycStatus = "FAILURE";
    }

    public String kycStatus() {
        return this.kycStatus;
    }

    public OfficallyValidDocument officallyValidDocument() {
        return this.officallyValidDocument;
    }

    public KYCID kycid() {
        return this.kycid;
    }

    public FullKycData fullKycData() {
        return this.fullKycData;
    }

    public NoKycData noKycData() {
        return this.noKycData;
    }

    public void addOfficallyValidDocument(
        OfficallyValidDocument anOfficallyValidDocument
    ) {
        this.assertArgumentNotNull(
                anOfficallyValidDocument,
                DefinedErrorCodes.ErrorCodes.OFFICALLY_VALID_DOCUMENT_REQUIRED.toString()
            );
        this.officallyValidDocument = anOfficallyValidDocument;
    }

    public void setProgramManagerId(ProgramManagerId programManagerId) {
        this.assertArgumentNotNull(
                programManagerId,
                DefinedErrorCodes.ErrorCodes.PROGRAM_MANAGER_ID_REQUIRED.toString()
            );
        this.programManagerId = programManagerId;
    }

    public void setKycid(KYCID kycid) {
        this.assertArgumentNotNull(
                kycid,
                DefinedErrorCodes.ErrorCodes.KYC_ID_REQUIRED.toString()
            );
        this.kycid = kycid;
    }

    public void addFullKycData(FullKycData fullKycData) {
        this.assertArgumentNotNull(
                fullKycData,
                DefinedErrorCodes.ErrorCodes.FULL_KYC_DATA_REQUIRED.toString()
            );
        this.fullKycData = fullKycData;
    }

    public void addNoKycData(NoKycData noKycData) {
        this.assertArgumentNotNull(
                noKycData,
                DefinedErrorCodes.ErrorCodes.NO_KYC_DATA_REQUIRED.toString()
            );
        this.noKycData = noKycData;
    }
}
