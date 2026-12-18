package com.integra.customermgmt.domain.model.KYC.CustomFields.ProgramManager;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.integra.customermgmt.domain.model.KYC.CustomFields.CustomFieldId;
import com.integra.customermgmt.domain.model.ProgramManagerId;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;
import java.util.HashSet;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link ProgramManagerCustomField} definition rules, change
 * require-searchable-for-unique-custom-field (spec custom-field-definition).
 */
class ProgramManagerCustomFieldTest {

    private static final ProgramManagerId PM = new ProgramManagerId("PM001");
    private static final String PM_SCOPE = "PROGRAM_MANAGER";
    private static final String NO_SCOPE = "NA";

    private static ProgramManagerCustomField create(String dataType, boolean searchable, boolean unique) {
        String scope = searchable ? PM_SCOPE : NO_SCOPE;
        return ProgramManagerCustomField.create(
                PM, new CustomFieldId("pan"), dataType, "pan", "pan description",
                searchable, unique, scope, new HashSet<>()).result;
    }

    private static void assertRejectedWith(DefinedErrorCodes.ErrorCodes code, String dataType,
            boolean searchable, boolean unique) {
        assertThatThrownBy(() -> create(dataType, searchable, unique))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage(code.toString());
    }

    @Test
    void create_uniqueAndSearchableText_assignsSearchKey() {
        ProgramManagerCustomField field = create("TEXT", true, true);

        assertThat(field.isUnique()).isTrue();
        assertThat(field.isSearchable()).isTrue();
        assertThat(field.mappedSearchKey()).isNotEqualTo(ProgramManagerCustomField.SearchKeys.NA);
    }

    @Test
    void create_uniqueAndNotSearchable_throwsUniqueFieldMustBeSearchable() {
        assertRejectedWith(DefinedErrorCodes.ErrorCodes.UNIQUE_FIELD_MUST_BE_SEARCHABLE, "TEXT", false, true);
    }

    @Test
    void create_notUniqueSearchable_assignsSearchKey() {
        ProgramManagerCustomField field = create("TEXT", true, false);

        assertThat(field.isUnique()).isFalse();
        assertThat(field.mappedSearchKey()).isNotEqualTo(ProgramManagerCustomField.SearchKeys.NA);
    }

    @Test
    void create_notUniqueNotSearchable_mapsToNA() {
        ProgramManagerCustomField field = create("TEXT", false, false);

        assertThat(field.isUnique()).isFalse();
        assertThat(field.mappedSearchKey()).isEqualTo(ProgramManagerCustomField.SearchKeys.NA);
    }

    @Test
    void create_uniqueListNotSearchable_throwsListCanNotBeUnique() {
        assertRejectedWith(DefinedErrorCodes.ErrorCodes.LIST_CUSTOM_FIELD_CAN_NOT_BE_UNIQUE, "LIST", false, true);
    }

    @Test
    void create_uniqueListSearchable_throwsListCanNotBeUnique() {
        assertRejectedWith(DefinedErrorCodes.ErrorCodes.LIST_CUSTOM_FIELD_CAN_NOT_BE_UNIQUE, "LIST", true, true);
    }

    @Test
    void create_nonUniqueNonSearchableList_succeeds() {
        ProgramManagerCustomField field = create("LIST", false, false);

        assertThat(field.dataType()).isEqualTo(ProgramManagerCustomField.DataType.LIST);
        assertThat(field.isUnique()).isFalse();
        assertThat(field.mappedSearchKey()).isEqualTo(ProgramManagerCustomField.SearchKeys.NA);
    }
}
