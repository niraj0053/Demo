package com.integra.customermgmt.domain.model.KYC.Person;

import com.integra.common.domain.model.Entity;
import com.integra.common.domain.model.ResultWithDomainEvent;
import com.integra.customermgmt.domain.model.BrokerId;
import com.integra.customermgmt.domain.model.Customer.CIFNumber;
import com.integra.customermgmt.domain.model.Group.GroupId;
import com.integra.customermgmt.domain.model.KYC.Account;
import com.integra.customermgmt.domain.model.KYC.ContactInformation;
import com.integra.customermgmt.domain.model.ProgramManagerId;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;
import java.util.HashMap;
import java.util.Map;
import lombok.ToString;

/**
 * Person
 */
@ToString
public class Person extends Entity {

    public enum SearchKeys {
        SK1,
        SK2,
        SK3,
        SK4,
        SK5,
        SK6,
        SK7,
        SK8,
    }

    private Status currentStatus;
    private BrokerId brokerId;
    private PersonID personID;
    private FullName name;
    private ContactInformation contactInformation;
    private Account settlementAccount;
    private ProgramManagerId programManagerId;
    private GroupId groupId;
    private CIFNumber cifNumber;
    private Map<String, Object> customFields = new HashMap<>();
    private Map<String, String> searchKeyValues = new HashMap<>();
    private String createdAt;

    protected Person(
        FullName aFullName,
        ContactInformation aContactInformation,
        PersonID aPersonID,
        Account aSettlementAccount,
        ProgramManagerId aProgramManagerId,
        GroupId aGroupId,
        CIFNumber aCifNumber,
        Map<String, Object> customFields,
        Map<String, String> searchKeyValues,
        BrokerId aBrokerId

    ) {
        this();
        this.setName(aFullName);
        this.setContactInformation(aContactInformation);
        this.setPersonID(aPersonID);
        this.setSettlementAccount(aSettlementAccount);
        this.setProtectManagerId(aProgramManagerId);
        this.setGroupId(aGroupId);
        this.setCifNumber(aCifNumber);
        this.setStatus(new Status());
        this.setCustomFields(customFields);
        this.addValuesToSearchKeyValues(searchKeyValues);
        this.setBrokerId(aBrokerId);
        this.createdAt = java.time.Instant.now().toString();
    }

    protected Person(
        FullName aFullName,
        ContactInformation aContactInformation,
        PersonID aPersonID,
        Status aStatus,
        Account aSettlementAccount,
        ProgramManagerId aProgramManagerId,
        GroupId aGroupId,
        CIFNumber aCifNumber,
        Map<String, Object> customFields,
        Map<String, String> searchKeyValues,
        BrokerId aBrokerId
    ) {
        this();
        this.setName(aFullName);
        this.setContactInformation(aContactInformation);
        this.setPersonID(aPersonID);
        this.setSettlementAccount(aSettlementAccount);
        this.setProtectManagerId(aProgramManagerId);
        this.setGroupId(aGroupId);
        this.setCifNumber(aCifNumber);
        this.setStatus(aStatus);
        this.setCustomFields(customFields);
        this.addValuesToSearchKeyValues(searchKeyValues);
        this.setBrokerId(aBrokerId);
        this.createdAt = java.time.Instant.now().toString();

    }

    protected Person(
        FullName aFullName,
        ContactInformation aContactInformation,
        PersonID aPersonID,
        Account aSettlementAccount,
        ProgramManagerId aProgramManagerId
    ) {
        this();
        this.setName(aFullName);
        this.setContactInformation(aContactInformation);
        this.setPersonID(aPersonID);
        this.setSettlementAccount(aSettlementAccount);
        this.setProtectManagerId(aProgramManagerId);
        this.createdAt = java.time.Instant.now().toString();
    }

    protected Person() {
        super();
    }

    public static ResultWithDomainEvent<Person, PersonRegistered> register(
        FullName aFullName,
        ContactInformation aContactInformation,
        PersonID aPersonID,
        Account aSettlementAccount,
        ProgramManagerId aProgramManagerId,
        GroupId aGroupId,
        CIFNumber cifNumber,
        Map<String, Object> customFields,
        Map<String, String> searchKeyValues,
        BrokerId brokerId
    ) {
        Person aPerson = new Person(
            aFullName,
            aContactInformation,
            aPersonID,
            aSettlementAccount,
            aProgramManagerId,
            aGroupId,
            cifNumber,
            customFields,
            searchKeyValues,
            brokerId
        );
        return new ResultWithDomainEvent<>(
            aPerson,
            new PersonRegistered(aPerson)
        );
    }

    public PersonContactInformationChanged changeContactInformation(
        ContactInformation aContactInformation
    ) {
        this.setContactInformation(aContactInformation);
        return new PersonContactInformationChanged(
            new Person(
                this.name,
                this.contactInformation,
                this.personID,
                this.settlementAccount,
                this.programManagerId
            )
        );
    }

    public PersonEmailAddressChanged changeEmailAddress(
        ContactInformation aContactInformation
    ) {
        this.setContactInformation(aContactInformation);
        return new PersonEmailAddressChanged(
            new Person(
                this.name,
                this.contactInformation,
                this.personID,
                this.settlementAccount,
                this.programManagerId
            )
        );
    }

    public PersonPostalAddressChanged changePostalAddress(
        ContactInformation aContactInformation
    ) {
        this.setContactInformation(aContactInformation);
        return new PersonPostalAddressChanged(
            new Person(
                this.name,
                this.contactInformation,
                this.personID,
                this.settlementAccount,
                this.programManagerId
            )
        );
    }

    public PersonMobileNumberChanged changeMobileNumber(
        ContactInformation aContactInformation
    ) {
        this.setContactInformation(aContactInformation);
        return new PersonMobileNumberChanged(
            new Person(
                this.name,
                this.contactInformation,
                this.personID,
                this.settlementAccount,
                this.programManagerId
            )
        );
    }

    public PersonFullNameChanged changeName(FullName aName) {
        this.setName(aName);
        return new PersonFullNameChanged(
            new Person(
                this.name,
                this.contactInformation,
                this.personID,
                this.settlementAccount,
                this.programManagerId
            )
        );
    }

    public PersonProfileUpdatedEvent changeProfile(
        FullName aName,
        ContactInformation aContactInformation,
        Account aSettlementAccount

    ) {
        this.setName(aName);
        this.setContactInformation(aContactInformation);
        this.setSettlementAccount(aSettlementAccount);
        return new PersonProfileUpdatedEvent(new Person(
                this.name,
                this.contactInformation,
                this.personID,
                this.settlementAccount,
                this.programManagerId
        ));
    }

    public CustomFieldChanged changeCustomField(
        String fieldName,
        Object fieldValue
    ) {
        this.customFields.put(fieldName, fieldValue);
        return new CustomFieldChanged(this, fieldName, fieldValue);
    }

   public SearchKeyChanged changeSearchkey(
        String searchKey,
        String fieldValue
    ) {
        searchKeyValues.put(searchKey, fieldValue);
        return new SearchKeyChanged(this);
    }

    public PersonSettlementAccountChanged changeSettlementAccount(
        Account aSettlementAccount
    ) {
        this.setSettlementAccount(aSettlementAccount);
        return new PersonSettlementAccountChanged(
            new Person(
                this.name,
                this.contactInformation,
                this.personID,
                this.settlementAccount,
                this.programManagerId
            )
        );
    }

    public PersonGroupChanged changeGroup(GroupId aGroupId) {
        this.setGroupId(aGroupId);
        return new PersonGroupChanged(
            new Person(
                this.name,
                this.contactInformation,
                this.personID,
                this.settlementAccount,
                this.programManagerId
            )
        );
    }

    public PersonAdded add(CIFNumber cifNumber) {
        this.setCifNumber(cifNumber);
        return new PersonAdded(
            new Person(
                this.name,
                this.contactInformation,
                this.personID,
                this.settlementAccount,
                this.programManagerId,
                this.groupId,
                this.cifNumber,
                this.customFields,
                this.searchKeyValues,
                this.brokerId
            )
        );
    }

    public Status currentStatus() {
        return this.currentStatus;
    }

    public FullName name() {
        return this.name;
    }

    public ContactInformation contactInformation() {
        return this.contactInformation;
    }

    public PersonID personID() {
        return this.personID;
    }

    public Account settlementAccount() {
        return this.settlementAccount;
    }

    public BrokerId brokerId() {
        return this.brokerId;
    }

    public ProgramManagerId programManagerId() {
        return this.programManagerId;
    }

    public GroupId groupId() {
        return this.groupId;
    }

    public CIFNumber cifNumber() {
        return this.cifNumber;
    }

    public String createdAt() {
        return this.createdAt;
    }

    public Map<String, Object> customFields() {
        return this.customFields;
    }

    public String getSearchKeyValue(String searckKey) {
        searckKey = searckKey.toUpperCase();
        return this.searchKeyValues.get(searckKey);
    }

    protected void setStatus(Status currentStatus) {
        this.assertArgumentNotNull(
                currentStatus,
                DefinedErrorCodes.ErrorCodes.PERSON_STATUS_REQUIRED.toString()
            );
        this.currentStatus = currentStatus;
    }

    protected void setContactInformation(
        ContactInformation aContactInformation
    ) {
        this.assertArgumentNotNull(
                aContactInformation,
                DefinedErrorCodes.ErrorCodes.PERSON_CONTACT_INFORMATION_REQUIRED.toString()
            );
        this.contactInformation = aContactInformation;
    }

    protected void setName(FullName aName) {
        this.assertArgumentNotNull(
                aName,
                DefinedErrorCodes.ErrorCodes.PERSON_NAME_REQUIRED.toString()
            );
        this.name = aName;
    }

    protected void setPersonID(PersonID aPersonID) {
        this.assertArgumentNotNull(
                aPersonID,
                DefinedErrorCodes.ErrorCodes.PERSON_ID_REQUIRED.toString()
            );
        this.personID = aPersonID;
    }

    protected void setBrokerId(BrokerId aBrokerId) {
        this.brokerId = aBrokerId;
    }

    protected void setSettlementAccount(Account aSettlementAccount) {
        this.assertArgumentNotNull(
                aSettlementAccount,
                DefinedErrorCodes.ErrorCodes.SETTLEMENT_ACCOUNT_IS_REQUIRED.toString()
            );
        this.settlementAccount = aSettlementAccount;
    }

    protected void setProtectManagerId(ProgramManagerId aProgramManagerId) {
        this.assertArgumentNotNull(
                aProgramManagerId,
                DefinedErrorCodes.ErrorCodes.PROGRAM_MANAGER_ID_REQUIRED.toString()
            );
        this.programManagerId = aProgramManagerId;
    }

    protected void setGroupId(GroupId aGroupId) {
        this.assertArgumentNotNull(
                aGroupId,
                DefinedErrorCodes.ErrorCodes.GROUP_ID_REQUIRED.toString()
            );
        this.groupId = aGroupId;
    }

    protected void setCifNumber(CIFNumber cifNumber) {
        this.assertArgumentNotNull(
                cifNumber,
                DefinedErrorCodes.ErrorCodes.CIF_NUMBER_REQUIRED.toString()
            );
        this.cifNumber = cifNumber;
    }

    protected void setCustomFields(Map<String, Object> customFields) {
        this.assertArgumentNotNull(
                customFields,
                DefinedErrorCodes.ErrorCodes.CUSTOM_FIELDS_REQUIRED.toString()
            );
        this.customFields = customFields;
    }

    protected void addValuesToSearchKeyValues(
        Map<String, String> searchKeyValues
    ) {
        this.assertArgumentNotNull(
                searchKeyValues,
                DefinedErrorCodes.ErrorCodes.SEARCH_KEY_VALUES_REQUIRED.toString()
            );

        for (SearchKeys searchKey : SearchKeys.values()) {
            if (searchKeyValues.containsKey(searchKey.name())) {
                this.searchKeyValues.put(
                        searchKey.name(),
                        searchKeyValues.get(searchKey.name())
                    );
            } else {
                this.searchKeyValues.put(searchKey.name(), "na");
            }
        }
    }

    protected void setSearchKeyValues(Map<String, String> searchKeyValues) {
        this.assertArgumentNotNull(
                searchKeyValues,
                DefinedErrorCodes.ErrorCodes.SEARCH_KEY_VALUES_REQUIRED.toString()
            );
        this.searchKeyValues = searchKeyValues;
    }

    public PersonActivated activate(String reason) {
        this.assertArgumentNotEmpty(
                reason,
                DefinedErrorCodes.ErrorCodes.REASON_REQUIRED_TO_ACTIVATE_PERSON.toString()
            );
        this.assertArgumentNotNull(
                reason,
                DefinedErrorCodes.ErrorCodes.REASON_REQUIRED_TO_ACTIVATE_PERSON.toString()
            );
        this.currentStatus = this.currentStatus.changeStatusToActive(reason);
        return new PersonActivated(
            new Person(
                this.name,
                this.contactInformation,
                this.personID,
                this.currentStatus,
                this.settlementAccount,
                this.programManagerId,
                this.groupId,
                this.cifNumber,
                this.customFields,
                this.searchKeyValues,
                this.brokerId
            )
        );
    }

    public PersonBlocked block(String reason) {
        this.assertArgumentNotEmpty(
                reason,
                DefinedErrorCodes.ErrorCodes.REASON_REQUIRED_TO_BLOCK_PERSON.toString()
            );
        this.assertArgumentNotNull(
                reason,
                DefinedErrorCodes.ErrorCodes.REASON_REQUIRED_TO_BLOCK_PERSON.toString()
            );
        this.currentStatus = this.currentStatus.changeStatusToBlock(reason);
        return new PersonBlocked(
            new Person(
                this.name,
                this.contactInformation,
                this.personID,
                this.currentStatus,
                this.settlementAccount,
                this.programManagerId,
                this.groupId,
                this.cifNumber,
                this.customFields,
                this.searchKeyValues,
                this.brokerId
            )
        );
    }

    public PersonSuspended suspend(String reason) {
        this.assertArgumentNotEmpty(
                reason,
                DefinedErrorCodes.ErrorCodes.REASON_REQUIRED_TO_SUSPEND_PERSON.toString()
            );
        this.assertArgumentNotNull(
                reason,
                DefinedErrorCodes.ErrorCodes.REASON_REQUIRED_TO_SUSPEND_PERSON.toString()
            );
        this.currentStatus = this.currentStatus.changeStatusToSuspend(reason);
        return new PersonSuspended(
            new Person(
                this.name,
                this.contactInformation,
                this.personID,
                this.currentStatus,
                this.settlementAccount,
                this.programManagerId,
                this.groupId,
                this.cifNumber,
                this.customFields,
                this.searchKeyValues,
                this.brokerId
            )
        );
    }
}
