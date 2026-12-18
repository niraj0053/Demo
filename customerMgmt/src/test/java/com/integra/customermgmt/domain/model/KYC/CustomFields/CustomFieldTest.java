package com.integra.customermgmt.domain.model.KYC.CustomFields;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link CustomField} definition rules, change require-searchable-for-unique-custom-field
 * (spec custom-field-definition).
 */
class CustomFieldTest {

    private static final String GLOBAL_SCOPE = "GLOBAL";
    private static final String NO_SCOPE = "NA";

    private static CustomField create(String dataType, boolean searchable, boolean unique) {
        String scope = searchable ? GLOBAL_SCOPE : NO_SCOPE;
        return CustomField.create(
                new CustomFieldId("pan"), dataType, "pan", "pan description", searchable, unique, scope).result;
    }

    private static void assertRejectedWith(DefinedErrorCodes.ErrorCodes code, String dataType,
            boolean searchable, boolean unique) {
        assertThatThrownBy(() -> create(dataType, searchable, unique))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage(code.toString());
    }

    @Test
    void create_uniqueAndSearchableText_succeeds() {
        CustomField field = create("TEXT", true, true);

        assertThat(field.isUnique()).isTrue();
        assertThat(field.isSearchable()).isTrue();
    }

    @Test
    void create_uniqueAndNotSearchable_throwsUniqueFieldMustBeSearchable() {
        assertRejectedWith(DefinedErrorCodes.ErrorCodes.UNIQUE_FIELD_MUST_BE_SEARCHABLE, "TEXT", false, true);
    }

    @Test
    void create_notUniqueAndSearchable_succeeds() {
        CustomField field = create("TEXT", true, false);

        assertThat(field.isUnique()).isFalse();
        assertThat(field.isSearchable()).isTrue();
    }

    @Test
    void create_notUniqueAndNotSearchable_succeeds() {
        CustomField field = create("TEXT", false, false);

        assertThat(field.isUnique()).isFalse();
        assertThat(field.isSearchable()).isFalse();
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
        CustomField field = create("LIST", false, false);

        assertThat(field.dataType()).isEqualTo(CustomField.DataType.LIST);
        assertThat(field.isUnique()).isFalse();
        assertThat(field.isSearchable()).isFalse();
    }
}
