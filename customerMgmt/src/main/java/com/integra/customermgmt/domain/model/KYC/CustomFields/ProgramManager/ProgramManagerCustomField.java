package com.integra.customermgmt.domain.model.KYC.CustomFields.ProgramManager;

import com.integra.common.domain.model.DomainEvent;
import com.integra.common.domain.model.Entity;
import com.integra.common.domain.model.ResultWithDomainEvent;
import com.integra.customermgmt.domain.model.KYC.CustomFields.CustomFieldId;
import com.integra.customermgmt.domain.model.ProgramManagerId;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;
import java.util.HashSet;
import java.util.Set;
import lombok.ToString;

/**
 * ProgramManagerCustomField
 */
@ToString
public class ProgramManagerCustomField extends Entity {

    public enum DataType {
        TEXT,
        LIST,
    }

    public enum SearchScope {
        NA,
        GLOBAL,
        PROGRAM_MANAGER,
    }

    public enum SearchKeys {
        NA,
        SK1,
        SK2,
        SK3,
        SK4,
        SK5,
        SK6,
        SK7,
        SK8,
    }

    private static final Integer SearchKeysSize =
        SearchKeys.values().length - 1;

    private ProgramManagerId programManagerId;
    private CustomFieldId customFieldId;
    private DataType dataType;
    private String name;
    private String description;
    private Boolean isSearchable;
    private Boolean isUnique;
    private SearchScope searchScope;
    private SearchKeys mappedSearchKey;

    private ProgramManagerCustomField(
        ProgramManagerId programManagerId,
        CustomFieldId customFieldId,
        String dataType,
        String name,
        String description,
        Boolean isSearchable,
        Boolean isUnique,
        String searchScope,
        Set<String> mappedSearchKey
    ) {
        this.setProgramManagerId(programManagerId);
        this.setCustomFieldId(customFieldId);
        this.setDataType(dataType);
        this.setName(name);
        this.setDescription(description);

        this.assertStateTrue(
                this.isDataTypeValid(dataType),
                DefinedErrorCodes.ErrorCodes.INVALID_CUSTOM_FIELD_DATA_TYPE.toString()
            );
        this.setDataType(dataType);
        this.assertUniqueAllowedForDataType(isUnique);

        this.assertStateTrue(
                this.isSearchScopeValid(searchScope, isSearchable),
                DefinedErrorCodes.ErrorCodes.INVALID_SEARCH_SCOPE.toString()
            );
        this.setSearchScope(searchScope);

        this.setIsSearchable(isSearchable);
        this.setIsUnique(isUnique);

        if (isSearchable) this.setMappedSearchKey(
                this.assignSearchKey(mappedSearchKey).toString()
            );
        else this.setMappedSearchKey(SearchKeys.NA.toString());
    }

    public static ResultWithDomainEvent<
        ProgramManagerCustomField,
        DomainEvent
    > create(
        ProgramManagerId programManagerId,
        CustomFieldId customFieldId,
        String dataType,
        String name,
        String description,
        Boolean isSearchable,
        Boolean isUnique,
        String searchScope,
        Set<String> searchKeys
    ) {
        ProgramManagerCustomField customField = new ProgramManagerCustomField(
            programManagerId,
            customFieldId,
            dataType,
            name,
            description,
            isSearchable,
            isUnique,
            searchScope,
            searchKeys
        );
        return new ResultWithDomainEvent<>(
            customField,
            new ProgramManagerCustomFieldCreated(customField)
        );
    }

    public void setProgramManagerId(ProgramManagerId programManagerId) {
        this.assertArgumentNotNull(
                programManagerId,
                DefinedErrorCodes.ErrorCodes.PROGRAM_MANAGER_ID_CAN_NOT_BE_NULL.toString()
            );
        this.assertArgumentNotEmpty(
                programManagerId.id(),
                DefinedErrorCodes.ErrorCodes.PROGRAM_MANAGER_ID_CAN_NOT_BE_EMPTY.toString()
            );

        this.programManagerId = programManagerId;
    }

    private void setCustomFieldId(CustomFieldId customFieldId) {
        this.assertArgumentNotNull(
                customFieldId,
                DefinedErrorCodes.ErrorCodes.CUSTOM_FIELD_ID_CAN_NOT_BE_NULL.toString()
            );
        this.assertArgumentNotEmpty(
                customFieldId.id(),
                DefinedErrorCodes.ErrorCodes.CUSTOM_FIELD_ID_CAN_NOT_BE_EMPTY.toString()
            );
        this.customFieldId = customFieldId;
    }

    private void setDataType(String dataType) {
        this.assertArgumentNotNull(
                dataType,
                DefinedErrorCodes.ErrorCodes.DATA_TYPE_CAN_NOT_BE_NULL.toString()
            );
        this.assertArgumentNotEmpty(
                dataType,
                DefinedErrorCodes.ErrorCodes.DATA_TYPE_CAN_NOT_BE_EMPTY.toString()
            );

        this.dataType = DataType.valueOf(dataType.toUpperCase());
    }

    private void setName(String name) {
        this.assertArgumentNotNull(
                name,
                DefinedErrorCodes.ErrorCodes.CUSTOM_FIELD_NAME_CAN_NOT_BE_NULL.toString()
            );
        this.assertArgumentNotEmpty(
                name,
                DefinedErrorCodes.ErrorCodes.CUSTOM_FIELDS_NAME_CAN_NOT_BE_EMPTY.toString()
            );
        this.name = name;
    }

    private void setDescription(String description) {
        this.assertArgumentNotNull(
                description,
                DefinedErrorCodes.ErrorCodes.CUSTOM_FIELDS_DESCRIPTION_CAN_NOT_BE_NULL.toString()
            );
        this.assertArgumentNotEmpty(
                description,
                DefinedErrorCodes.ErrorCodes.CUSTOM_FIELDS_DESCRIPTION_CAN_NOT_BE_EMPTY.toString()
            );
        this.description = description;
    }

    private void setIsSearchable(Boolean isSearchable) {
        this.assertArgumentNotNull(
                isSearchable,
                DefinedErrorCodes.ErrorCodes.SEARCHABLE_FLAG_IS_REQUIRED.toString()
            );
        this.isSearchable = isSearchable;
    }

    private void assertUniqueAllowedForDataType(Boolean isUnique) {
        this.assertStateTrue(
                !(this.dataType() == DataType.LIST && Boolean.TRUE.equals(isUnique)),
                DefinedErrorCodes.ErrorCodes.LIST_CUSTOM_FIELD_CAN_NOT_BE_UNIQUE.toString()
            );
    }

    private void setIsUnique(Boolean isUnique) {
        this.assertArgumentNotNull(
                isUnique,
                DefinedErrorCodes.ErrorCodes.IS_UNIQUE_FLAG_IS_REQUIRED.toString()
            );
        this.assertStateTrue(
                !isUnique || this.isSearchable,
                DefinedErrorCodes.ErrorCodes.UNIQUE_FIELD_MUST_BE_SEARCHABLE.toString()
            );
        this.isUnique = isUnique;
    }

    private void setSearchScope(String searchScope) {
        this.assertArgumentNotNull(
                searchScope,
                DefinedErrorCodes.ErrorCodes.SEARCH_SCOPE_CAN_NOT_BE_NULL.toString()
            );
        this.assertArgumentNotEmpty(
                searchScope,
                DefinedErrorCodes.ErrorCodes.SEARCH_SCOPE_CAN_NOT_BE_EMPTY.toString()
            );

        Boolean isSearchScopeExists =
            searchScope.equalsIgnoreCase(SearchScope.NA.toString()) ||
            searchScope.equalsIgnoreCase(SearchScope.GLOBAL.toString()) ||
            searchScope.equalsIgnoreCase(
                SearchScope.PROGRAM_MANAGER.toString()
            );
        this.assertStateTrue(
                isSearchScopeExists,
                DefinedErrorCodes.ErrorCodes.INVALID_SEARCH_SCOPE.toString()
            );

        this.searchScope = SearchScope.valueOf(searchScope.toUpperCase());
    }

    private void setMappedSearchKey(String mappedSearchKey) {
        this.assertArgumentNotNull(
                mappedSearchKey,
                DefinedErrorCodes.ErrorCodes.MAPPED_SERACH_KEY_CAN_NOT_BE_NULL.toString()
            );
        this.assertArgumentNotEmpty(
                mappedSearchKey,
                DefinedErrorCodes.ErrorCodes.MAPPED_SERACH_KEY_CAN_NOT_BE_EMPTY.toString()
            );
        this.mappedSearchKey = SearchKeys.valueOf(
            mappedSearchKey.toUpperCase()
        );
    }

    public Boolean isDataTypeValid(String dataType) {
        this.assertArgumentNotNull(
                dataType,
                DefinedErrorCodes.ErrorCodes.DATA_TYPE_CAN_NOT_BE_NULL.toString()
            );
        this.assertArgumentNotEmpty(
                dataType,
                DefinedErrorCodes.ErrorCodes.DATA_TYPE_CAN_NOT_BE_EMPTY.toString()
            );
        for (DataType dt : DataType.values()) {
            if (dt.name().equalsIgnoreCase(dataType)) {
                return true;
            }
        }
        return false;
    }

    private Boolean isSearchScopeValid(
        String searchScope,
        Boolean isSearchable
    ) {
        this.assertArgumentNotNull(
                searchScope,
                DefinedErrorCodes.ErrorCodes.SEARCH_SCOPE_CAN_NOT_BE_NULL.toString()
            );
        this.assertArgumentNotEmpty(
                searchScope,
                DefinedErrorCodes.ErrorCodes.SEARCH_SCOPE_CAN_NOT_BE_EMPTY.toString()
            );
        this.assertArgumentNotNull(
                isSearchable,
                DefinedErrorCodes.ErrorCodes.SEARCHABLE_FLAG_IS_REQUIRED.toString()
            );
        Boolean isSearchScopeExists;
        if (isSearchable) {
            isSearchScopeExists =
                searchScope.equalsIgnoreCase(SearchScope.GLOBAL.toString()) ||
                searchScope.equalsIgnoreCase(
                    SearchScope.PROGRAM_MANAGER.toString()
                );

            return isSearchScopeExists;
        } else {
            isSearchScopeExists = searchScope.equalsIgnoreCase(
                SearchScope.NA.toString()
            );
            return isSearchScopeExists;
        }
    }

    private SearchKeys assignSearchKey(Set<String> mappedSearchKeys) {
        mappedSearchKeys.remove(SearchKeys.NA.name());

        this.assertStateTrue(
                (this.dataType == DataType.TEXT),
                DefinedErrorCodes.ErrorCodes.INVALID_SEARCH_KEY_DATA_TYPE.toString()
            );
        this.assertArgumentNotNull(
                mappedSearchKeys,
                DefinedErrorCodes.ErrorCodes.MAPPED_SERACH_KEY_CAN_NOT_BE_NULL.toString()
            );
        this.assertStateTrue(
                mappedSearchKeys.size() <= SearchKeysSize,
                DefinedErrorCodes.ErrorCodes.INVALID_SEARCH_KEYS_COUNT.toString()
            );
        if (mappedSearchKeys.size() == SearchKeysSize) this.assertStateTrue(
                false,
                DefinedErrorCodes.ErrorCodes.SEARCH_KEY_ASSIGNMENT_LIMIT_EXCEEDED.toString()
            );

        return this.assignKeys(mappedSearchKeys);
    }

    private SearchKeys assignKeys(Set<String> mappedSearchKeys) {
        Set<String> definedSearchKeys = new HashSet<>();
        for (SearchKeys key : SearchKeys.values()) {
            definedSearchKeys.add(key.name());
        }
        definedSearchKeys.remove(SearchKeys.NA.name());

        SearchKeys assignedKey = null;
        for (String key : definedSearchKeys) {
            if (!mappedSearchKeys.contains(key)) {
                assignedKey = SearchKeys.valueOf(key.toUpperCase());
                break;
            }
        }

        return assignedKey;
    }

    public CustomFieldId customFieldId() {
        return customFieldId;
    }

    public DataType dataType() {
        return dataType;
    }

    public String name() {
        return name;
    }

    public String description() {
        return description;
    }

    public ProgramManagerId programManagerId() {
        return programManagerId;
    }

    public Boolean isSearchable() {
        return isSearchable;
    }

    public Boolean isUnique() {
        return isUnique;
    }

    public SearchScope searchScope() {
        return searchScope;
    }

    public SearchKeys mappedSearchKey() {
        return mappedSearchKey;
    }
}
