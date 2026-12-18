package com.integra.customermgmt.domain.model.KYC;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.integra.customermgmt.domain.model.KYC.CustomFields.CustomFieldId;
import com.integra.customermgmt.domain.model.KYC.CustomFields.ProgramManager.ProgramManagerCustomField;
import com.integra.customermgmt.domain.model.KYC.CustomFields.ProgramManager.ProgramManagerCustomFieldRepository;
import com.integra.customermgmt.domain.model.ProgramManagerId;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for {@link CustomFieldServices}, focused on change
 * add-person-custom-field-value-for-new-pm-field (spec person-custom-field-value).
 */
@ExtendWith(MockitoExtension.class)
class CustomFieldServicesTest {

    private static final ProgramManagerId PM = new ProgramManagerId("PM001");
    private static final ProgramManagerId OTHER_PM = new ProgramManagerId("PM002");

    @Mock
    private ProgramManagerCustomFieldRepository programManagerCustomFieldRepository;

    private CustomFieldServices customFieldServices;

    @BeforeEach
    void setUp() {
        customFieldServices = new CustomFieldServices(programManagerCustomFieldRepository);
    }

    // ---------------------------------------------------------------- fixtures

    private static ProgramManagerCustomField textField(String id) {
        return ProgramManagerCustomField.create(
                PM, new CustomFieldId(id), "TEXT", id, id + " description",
                false, false, "NA", new HashSet<>()).result;
    }

    private static ProgramManagerCustomField listField(String id) {
        return ProgramManagerCustomField.create(
                PM, new CustomFieldId(id), "LIST", id, id + " description",
                false, false, "NA", new HashSet<>()).result;
    }

    /** Searchable TEXT field mapped to SK3 (all other keys are already taken). */
    private static ProgramManagerCustomField searchableTextFieldOnSk3(String id) {
        Set<String> taken = new HashSet<>(Set.of("SK1", "SK2", "SK4", "SK5", "SK6", "SK7", "SK8"));
        return ProgramManagerCustomField.create(
                PM, new CustomFieldId(id), "TEXT", id, id + " description",
                true, true, "PROGRAM_MANAGER", taken).result;
    }

    private static String code(DefinedErrorCodes.ErrorCodes c) {
        return c.toString();
    }

    // ---------------------------------------------------------------- isDefined

    @Nested
    @DisplayName("isDefined")
    class IsDefined {

        @Test
        @DisplayName("returns true when the field is defined for the PM")
        void should_return_true_when_field_defined_for_pm() {
            when(programManagerCustomFieldRepository.existsByIdAndProgramManagerId(new CustomFieldId("pan"), PM))
                    .thenReturn(true);

            assertThat(customFieldServices.isDefined(PM, "pan")).isTrue();
        }

        @Test
        @DisplayName("returns false when the field is not defined for the PM")
        void should_return_false_when_field_not_defined() {
            when(programManagerCustomFieldRepository.existsByIdAndProgramManagerId(new CustomFieldId("pan"), PM))
                    .thenReturn(false);

            assertThat(customFieldServices.isDefined(PM, "pan")).isFalse();
        }

        @Test
        @DisplayName("looks the field up scoped to the requesting PM (field of another PM is not defined)")
        void should_return_false_when_field_defined_only_for_other_pm() {
            when(programManagerCustomFieldRepository.existsByIdAndProgramManagerId(new CustomFieldId("pan"), OTHER_PM))
                    .thenReturn(false);

            assertThat(customFieldServices.isDefined(OTHER_PM, "pan")).isFalse();
            verify(programManagerCustomFieldRepository).existsByIdAndProgramManagerId(new CustomFieldId("pan"), OTHER_PM);
            verify(programManagerCustomFieldRepository, never()).existsByIdAndProgramManagerId(any(), org.mockito.ArgumentMatchers.eq(PM));
        }

        @Test
        @DisplayName("rejects an empty custom field id with CUSTOM_FIELD_ID_REQUIRED before hitting the repository")
        void should_throw_when_custom_field_id_empty() {
            assertThatThrownBy(() -> customFieldServices.isDefined(PM, ""))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage(code(DefinedErrorCodes.ErrorCodes.CUSTOM_FIELD_ID_REQUIRED));
            verify(programManagerCustomFieldRepository, never()).existsByIdAndProgramManagerId(any(), any());
        }
    }

    // ---------------------------------------------------------------- validateFieldValue

    @Nested
    @DisplayName("validateFieldValue")
    class ValidateFieldValue {

        @Test
        @DisplayName("accepts a String for a TEXT field")
        void should_pass_when_text_field_given_string() {
            when(programManagerCustomFieldRepository.findByIdAndProgramManagerId(new CustomFieldId("pan"), PM))
                    .thenReturn(textField("pan"));

            assertThatCode(() -> customFieldServices.validateFieldValue(PM, "pan", "ABCDE1234F"))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("rejects a list for a TEXT field with INVALID_CUSTOM_FIELD_VALUE")
        void should_throw_invalid_value_when_text_field_given_list() {
            when(programManagerCustomFieldRepository.findByIdAndProgramManagerId(new CustomFieldId("pan"), PM))
                    .thenReturn(textField("pan"));

            assertThatThrownBy(() -> customFieldServices.validateFieldValue(PM, "pan", List.of("A", "B")))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage(code(DefinedErrorCodes.ErrorCodes.INVALID_CUSTOM_FIELD_VALUE));
        }

        @Test
        @DisplayName("accepts a list of Strings for a LIST field")
        void should_pass_when_list_field_given_list_of_strings() {
            when(programManagerCustomFieldRepository.findByIdAndProgramManagerId(new CustomFieldId("langs"), PM))
                    .thenReturn(listField("langs"));

            assertThatCode(() -> customFieldServices.validateFieldValue(PM, "langs", List.of("EN", "HI")))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("rejects a plain String for a LIST field with INVALID_CUSTOM_FIELD_VALUE")
        void should_throw_invalid_value_when_list_field_given_string() {
            when(programManagerCustomFieldRepository.findByIdAndProgramManagerId(new CustomFieldId("langs"), PM))
                    .thenReturn(listField("langs"));

            assertThatThrownBy(() -> customFieldServices.validateFieldValue(PM, "langs", "EN"))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage(code(DefinedErrorCodes.ErrorCodes.INVALID_CUSTOM_FIELD_VALUE));
        }

        @Test
        @DisplayName("loads the definition scoped to the requesting PM")
        void should_load_definition_by_id_and_pm() {
            when(programManagerCustomFieldRepository.findByIdAndProgramManagerId(new CustomFieldId("pan"), PM))
                    .thenReturn(textField("pan"));

            customFieldServices.validateFieldValue(PM, "pan", "X");

            verify(programManagerCustomFieldRepository).findByIdAndProgramManagerId(new CustomFieldId("pan"), PM);
        }
    }

    // ---------------------------------------------------------------- validateField

    @Nested
    @DisplayName("validateField")
    class ValidateField {

        @Test
        @DisplayName("accepts a String for a TEXT field")
        void should_pass_when_text_given_string() {
            assertThatCode(() -> customFieldServices.validateField("pan", "ABCDE1234F", textField("pan")))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("rejects a list for a TEXT field with INVALID_CUSTOM_FIELD_VALUE")
        void should_throw_when_text_given_list() {
            assertThatThrownBy(() -> customFieldServices.validateField("pan", List.of("A"), textField("pan")))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage(code(DefinedErrorCodes.ErrorCodes.INVALID_CUSTOM_FIELD_VALUE));
        }

        @Test
        @DisplayName("rejects a number for a TEXT field with INVALID_CUSTOM_FIELD_VALUE")
        void should_throw_when_text_given_number() {
            assertThatThrownBy(() -> customFieldServices.validateField("pan", 12345, textField("pan")))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage(code(DefinedErrorCodes.ErrorCodes.INVALID_CUSTOM_FIELD_VALUE));
        }

        @Test
        @DisplayName("rejects null for a TEXT field with INVALID_CUSTOM_FIELD_VALUE")
        void should_throw_when_text_given_null() {
            assertThatThrownBy(() -> customFieldServices.validateField("pan", null, textField("pan")))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage(code(DefinedErrorCodes.ErrorCodes.INVALID_CUSTOM_FIELD_VALUE));
        }

        @Test
        @DisplayName("accepts a list of Strings for a LIST field")
        void should_pass_when_list_given_list_of_strings() {
            assertThatCode(() -> customFieldServices.validateField("langs", List.of("EN", "HI"), listField("langs")))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("rejects a plain String for a LIST field with INVALID_CUSTOM_FIELD_VALUE")
        void should_throw_when_list_given_string() {
            assertThatThrownBy(() -> customFieldServices.validateField("langs", "EN", listField("langs")))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage(code(DefinedErrorCodes.ErrorCodes.INVALID_CUSTOM_FIELD_VALUE));
        }

        @Test
        @DisplayName("rejects a list containing a non-String for a LIST field with INVALID_CUSTOM_FIELD_VALUE")
        void should_throw_when_list_contains_non_string() {
            assertThatThrownBy(() -> customFieldServices.validateField("langs", List.of("EN", 1), listField("langs")))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage(code(DefinedErrorCodes.ErrorCodes.INVALID_CUSTOM_FIELD_VALUE));
        }
    }

    // ---------------------------------------------------------------- getCustomFieldDataType

    @Nested
    @DisplayName("getCustomFieldDataType")
    class GetCustomFieldDataType {

        @Test
        @DisplayName("returns the PM's field definition when it exists")
        void should_return_definition_when_found() {
            ProgramManagerCustomField pan = textField("pan");
            when(programManagerCustomFieldRepository.findByIdAndProgramManagerId(new CustomFieldId("pan"), PM))
                    .thenReturn(pan);

            assertThat(customFieldServices.getCustomFieldDataType(PM, "pan")).isSameAs(pan);
        }

        @Test
        @DisplayName("rejects a missing definition with CUSTOM_FIELD_NOT_DEFINED")
        void should_throw_not_defined_when_repository_returns_null() {
            when(programManagerCustomFieldRepository.findByIdAndProgramManagerId(new CustomFieldId("pan"), PM))
                    .thenReturn(null);

            assertThatThrownBy(() -> customFieldServices.getCustomFieldDataType(PM, "pan"))
                    .isInstanceOf(NoSuchElementException.class)
                    .hasMessage(code(DefinedErrorCodes.ErrorCodes.CUSTOM_FIELD_NOT_DEFINED));
        }
    }

    // ---------------------------------------------------------------- getSearchKeysValues

    @Nested
    @DisplayName("getSearchKeysValues")
    class GetSearchKeysValues {

        @Test
        @DisplayName("maps a searchable field value to its search key (SK3)")
        void should_map_value_to_search_key_when_field_searchable() {
            when(programManagerCustomFieldRepository.findByProgramManagerId(PM))
                    .thenReturn(Set.of(searchableTextFieldOnSk3("pan")));

            Map<String, String> result = customFieldServices.getSearchKeysValues(PM, Map.of("pan", "ABCDE1234F"));

            assertThat(result).containsExactly(Map.entry("SK3", "ABCDE1234F"));
        }

        @Test
        @DisplayName("returns no search key for a non-searchable field")
        void should_return_empty_when_field_not_searchable() {
            when(programManagerCustomFieldRepository.findByProgramManagerId(PM))
                    .thenReturn(Set.of(textField("State")));

            Map<String, String> result = customFieldServices.getSearchKeysValues(PM, Map.of("State", "KA"));

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("skips a searchable field that is not in the submitted values")
        void should_skip_searchable_field_not_submitted() {
            when(programManagerCustomFieldRepository.findByProgramManagerId(PM))
                    .thenReturn(Set.of(searchableTextFieldOnSk3("pan")));

            Map<String, String> result = customFieldServices.getSearchKeysValues(PM, Map.of("State", "KA"));

            assertThat(result).isEmpty();
        }
    }
}
