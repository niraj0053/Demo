package com.integra.customermgmt.domain.model.KYC.CustomFields;

import com.integra.common.domain.model.DomainEvent;
import com.integra.common.domain.model.Entity;
import com.integra.common.domain.model.ResultWithDomainEvent;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;
import lombok.ToString;

/**
 * CustomField
 */
@ToString
public class CustomField extends Entity {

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

    private CustomFieldId customFieldId;
    private DataType dataType;
    private String name;
    private String description;
    private Boolean isSearchable;
    private Boolean isUnique;
    private SearchScope searchScope;

    private CustomField(
        CustomFieldId customFieldId,
        String dataType,
        String name,
        String description,
        Boolean isSearchable,
        Boolean isUnique,
        String searchScope
    ) {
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
    }

    public static ResultWithDomainEvent<CustomField, DomainEvent> create(
        CustomFieldId customFieldId,
        String dataType,
        String name,
        String description,
        Boolean isSearchable,
        Boolean isUnique,
        String searchScope
    ) {
        CustomField customField = new CustomField(
            customFieldId,
            dataType,
            name,
            description,
            isSearchable,
            isUnique,
            searchScope
        );
        return new ResultWithDomainEvent<>(
            customField,
            new CustomFieldCreated(customField)
        );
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
                DefinedErrorCodes.ErrorCodes.CUSTOM_FIELDS_NAME_CAN_NOT_BE_NULL.toString()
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

        this.assertArgumentFalse(
                this.dataType() == DataType.LIST && isSearchable == true,
                DefinedErrorCodes.ErrorCodes.INVALID_SEARCHABLE_FLAG_FOR_LIST_DATA_TYPE.toString()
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

    public Boolean isSearchable() {
        return isSearchable;
    }

    public Boolean isUnique(){
        return isUnique;
    }

    public SearchScope searchScope() {
        return searchScope;
    }
}
