package com.integra.customermgmt.domain.model.KYC.Merchant;

import com.integra.common.domain.model.Entity;
import com.integra.common.domain.model.ResultWithDomainEvent;
import com.integra.customermgmt.domain.model.Customer.CIFNumber;
import com.integra.customermgmt.domain.model.KYC.Account;
import com.integra.customermgmt.domain.model.KYC.ContactInformation;
import com.integra.customermgmt.domain.model.ProgramManagerId;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;
import lombok.ToString;

/**
 * Merchant
 */
@ToString
public class Merchant extends Entity {

    private String name;
    private MerchantId merchantId;
    private Account settlementAccount;
    private ContactInformation contactInformation;
    private ProgramManagerId programManagerId;
    private CIFNumber cifNumber;

    protected Merchant() {
        super();
    }

    protected Merchant(
        MerchantId aMerchantId,
        Account aSettlementAccount,
        String aName,
        ContactInformation aContactInformation,
        ProgramManagerId aProgramManagerId,
        CIFNumber aCifNumber
    ) {
        this();
        this.setMerchantId(aMerchantId);
        this.setSettlementAccount(aSettlementAccount);
        this.setName(aName);
        this.setContactInformation(aContactInformation);
        this.setProgramManagerId(aProgramManagerId);
        this.setCifNumber(aCifNumber);
    }

    protected Merchant(
        MerchantId aMerchantId,
        Account aSettlementAccount,
        String aName,
        ContactInformation aContactInformation,
        ProgramManagerId aProgramManagerId
    ) {
        this();
        this.setMerchantId(aMerchantId);
        this.setSettlementAccount(aSettlementAccount);
        this.setName(aName);
        this.setContactInformation(aContactInformation);
        this.setProgramManagerId(aProgramManagerId);
    }

    public static ResultWithDomainEvent<Merchant, MerchantRegistered> register(
        MerchantId aMerchantId,
        Account aSettlementAccount,
        String aName,
        ContactInformation aContactInformation,
        ProgramManagerId aProgramManagerId
    ) {
        Merchant aMerchant = new Merchant(
            aMerchantId,
            aSettlementAccount,
            aName,
            aContactInformation,
            aProgramManagerId
        );
        return new ResultWithDomainEvent<Merchant, MerchantRegistered>(
            aMerchant,
            new MerchantRegistered(aMerchant)
        );
    }

    public MerchantId merchantId() {
        return this.merchantId;
    }

    public Account settlementAccount() {
        return this.settlementAccount;
    }

    public String name() {
        return this.name;
    }

    public ContactInformation contactInformation() {
        return this.contactInformation;
    }

    public ProgramManagerId programManagerId() {
        return this.programManagerId;
    }

    public CIFNumber cifNumber() {
        return this.cifNumber;
    }

    public MerchantContactInformationChanged changeContactInformation(
        ContactInformation aContactInformation
    ) {
        this.setContactInformation(aContactInformation);
        return new MerchantContactInformationChanged(
            new Merchant(
                this.merchantId,
                this.settlementAccount,
                this.name,
                this.contactInformation,
                this.programManagerId,
                this.cifNumber
            )
        );
    }

    public MerchantSettlementAccountChanged changeSettlementAccount(
        Account anAccount
    ) {
        this.setSettlementAccount(anAccount);
        return new MerchantSettlementAccountChanged(
            new Merchant(
                this.merchantId,
                this.settlementAccount,
                this.name,
                this.contactInformation,
                programManagerId,
                this.cifNumber
            )
        );
    }

    public MerchantNameChanged changeName(String aName) {
        this.setName(aName);
        return new MerchantNameChanged(
            new Merchant(
                this.merchantId,
                this.settlementAccount,
                this.name,
                this.contactInformation,
                programManagerId,
                this.cifNumber
            )
        );
    }

    public MerchantAdded add(CIFNumber cifNumber) {
        this.setCifNumber(cifNumber);
        return new MerchantAdded(
            new Merchant(
                this.merchantId,
                this.settlementAccount,
                this.name,
                this.contactInformation,
                programManagerId,
                this.cifNumber
            )
        );
    }

    private void setMerchantId(MerchantId aMerchantId) {
        this.assertArgumentNotNull(
                aMerchantId,
                DefinedErrorCodes.ErrorCodes.MERCHANT_ID_IS_REQUIRED.toString()
            );
        this.merchantId = aMerchantId;
    }

    private void setSettlementAccount(Account anAccount) {
        this.assertArgumentNotNull(
                anAccount,
                DefinedErrorCodes.ErrorCodes.SETTLEMENT_ACCOUNT_IS_REQUIRED.toString()
            );
        this.settlementAccount = anAccount;
    }

    private void setName(String aName) {
        this.assertArgumentNotEmpty(
                aName,
                DefinedErrorCodes.ErrorCodes.MERCHANT_NAME_IS_REQUIRED.toString()
            );
        this.name = aName;
    }

    private void setContactInformation(ContactInformation aContactInformation) {
        this.assertArgumentNotNull(
                aContactInformation,
                DefinedErrorCodes.ErrorCodes.MERCHANT_CONTACT_INFORMATION_IS_REQUIRED.toString()
            );
        this.contactInformation = aContactInformation;
    }

    public void setProgramManagerId(ProgramManagerId aProgramManagerId) {
        this.assertArgumentNotNull(
                aProgramManagerId,
                DefinedErrorCodes.ErrorCodes.PROGRAM_MANAGER_ID_REQUIRED.toString()
            );
        this.programManagerId = aProgramManagerId;
    }

    public void setCifNumber(CIFNumber cifNumber) {
        this.assertArgumentNotNull(
                cifNumber,
                DefinedErrorCodes.ErrorCodes.CIF_NUMBER_REQUIRED.toString()
            );
        this.cifNumber = cifNumber;
    }
}
