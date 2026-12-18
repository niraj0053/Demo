package com.integra.customermgmt.domain.model.KYC.Person;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.integra.customermgmt.domain.model.KYC.CustomFieldServices;
import com.integra.customermgmt.domain.model.KYC.CustomFields.CustomFieldId;
import com.integra.customermgmt.domain.model.KYC.CustomFields.ProgramManager.ProgramManagerCustomField;
import com.integra.customermgmt.domain.model.KYC.CustomFields.ProgramManager.ProgramManagerCustomFieldRepository;
import com.integra.customermgmt.domain.model.ProgramManagerId;
import com.integra.customermgmt.infrastructure.exceptionHandler.DefinedErrorCodes;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for {@link PersonCustomFieldService}, focused on change
 * add-person-custom-field-value-for-new-pm-field (spec person-custom-field-value).
 * Uses the real {@link CustomFieldServices} domain service over mocked repository ports.
 */
@ExtendWith(MockitoExtension.class)
class PersonCustomFieldServiceTest {

    private static final ProgramManagerId PM = new ProgramManagerId("PM001");
    private static final ProgramManagerId OTHER_PM = new ProgramManagerId("PM002");
    private static final PersonID PERSON_1001 = new PersonID("1001");

    @Mock
    private PersonRepository personRepository;

    @Mock
    private ProgramManagerCustomFieldRepository programManagerCustomFieldRepository;

    private PersonCustomFieldService service;

    @BeforeEach
    void setUp() {
        service = new PersonCustomFieldService(
                personRepository,
                new CustomFieldServices(programManagerCustomFieldRepository));
    }

    // ---------------------------------------------------------------- fixtures

    private static ProgramManagerCustomField textField(String id, boolean unique) {
        return ProgramManagerCustomField.create(
                PM, new CustomFieldId(id), "TEXT", id, id + " description",
                false, unique, "NA", new HashSet<>()).result;
    }

    private static ProgramManagerCustomField listField(String id) {
        return ProgramManagerCustomField.create(
                PM, new CustomFieldId(id), "LIST", id, id + " description",
                false, false, "NA", new HashSet<>()).result;
    }

    /** Unique, searchable TEXT field mapped to SK3. */
    private static ProgramManagerCustomField uniqueSearchableFieldOnSk3(String id) {
        Set<String> taken = new HashSet<>(Set.of("SK1", "SK2", "SK4", "SK5", "SK6", "SK7", "SK8"));
        return ProgramManagerCustomField.create(
                PM, new CustomFieldId(id), "TEXT", id, id + " description",
                true, true, "PROGRAM_MANAGER", taken).result;
    }

    private static String code(DefinedErrorCodes.ErrorCodes c) {
        return c.toString();
    }

    // ---------------------------------------------------------------- assertCustomFieldDefined

    @Nested
    @DisplayName("assertCustomFieldDefined")
    class AssertCustomFieldDefined {

        @Test
        @DisplayName("passes when the field is defined for the PM (even if no person holds the key yet)")
        void should_pass_when_field_defined_for_pm() {
            when(programManagerCustomFieldRepository.existsByIdAndProgramManagerId(new CustomFieldId("pan"), PM))
                    .thenReturn(true);

            assertThatCode(() -> service.assertCustomFieldDefined(PM, "pan")).doesNotThrowAnyException();
            verifyNoInteractions(personRepository);
        }

        @Test
        @DisplayName("rejects a field not defined for the PM with CUSTOM_FIELD_ID_NOT_EXISTS")
        void should_throw_not_exists_when_field_not_defined() {
            when(programManagerCustomFieldRepository.existsByIdAndProgramManagerId(new CustomFieldId("unknown"), PM))
                    .thenReturn(false);

            assertThatThrownBy(() -> service.assertCustomFieldDefined(PM, "unknown"))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage(code(DefinedErrorCodes.ErrorCodes.CUSTOM_FIELD_ID_NOT_EXISTS));
        }

        @Test
        @DisplayName("rejects a field defined only under another PM with CUSTOM_FIELD_ID_NOT_EXISTS")
        void should_throw_not_exists_when_field_defined_for_other_pm_only() {
            // pan exists for OTHER_PM only; lookup for PM returns false
            when(programManagerCustomFieldRepository.existsByIdAndProgramManagerId(new CustomFieldId("pan"), PM))
                    .thenReturn(false);

            assertThatThrownBy(() -> service.assertCustomFieldDefined(PM, "pan"))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage(code(DefinedErrorCodes.ErrorCodes.CUSTOM_FIELD_ID_NOT_EXISTS));
            verify(programManagerCustomFieldRepository, never())
                    .existsByIdAndProgramManagerId(any(), org.mockito.ArgumentMatchers.eq(OTHER_PM));
        }
    }

    // ---------------------------------------------------------------- assertCustomFieldValueValid

    @Nested
    @DisplayName("assertCustomFieldValueValid")
    class AssertCustomFieldValueValid {

        @Test
        @DisplayName("passes for a defined TEXT field with a String value")
        void should_pass_when_defined_text_field_given_string() {
            when(programManagerCustomFieldRepository.existsByIdAndProgramManagerId(new CustomFieldId("pan"), PM))
                    .thenReturn(true);
            when(programManagerCustomFieldRepository.findByIdAndProgramManagerId(new CustomFieldId("pan"), PM))
                    .thenReturn(textField("pan", false));

            assertThatCode(() -> service.assertCustomFieldValueValid(PM, "pan", "ABCDE1234F"))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("passes for a defined LIST field with a list of Strings")
        void should_pass_when_defined_list_field_given_list() {
            when(programManagerCustomFieldRepository.existsByIdAndProgramManagerId(new CustomFieldId("langs"), PM))
                    .thenReturn(true);
            when(programManagerCustomFieldRepository.findByIdAndProgramManagerId(new CustomFieldId("langs"), PM))
                    .thenReturn(listField("langs"));

            assertThatCode(() -> service.assertCustomFieldValueValid(PM, "langs", List.of("EN", "HI")))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("rejects an undefined field with CUSTOM_FIELD_ID_NOT_EXISTS before loading the definition")
        void should_throw_not_exists_and_skip_definition_load_when_field_not_defined() {
            when(programManagerCustomFieldRepository.existsByIdAndProgramManagerId(new CustomFieldId("unknown"), PM))
                    .thenReturn(false);

            assertThatThrownBy(() -> service.assertCustomFieldValueValid(PM, "unknown", "x"))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage(code(DefinedErrorCodes.ErrorCodes.CUSTOM_FIELD_ID_NOT_EXISTS));
            verify(programManagerCustomFieldRepository, never()).findByIdAndProgramManagerId(any(), any());
        }

        @Test
        @DisplayName("rejects a list for a TEXT field with INVALID_CUSTOM_FIELD_VALUE")
        void should_throw_invalid_value_when_text_field_given_list() {
            when(programManagerCustomFieldRepository.existsByIdAndProgramManagerId(new CustomFieldId("pan"), PM))
                    .thenReturn(true);
            when(programManagerCustomFieldRepository.findByIdAndProgramManagerId(new CustomFieldId("pan"), PM))
                    .thenReturn(textField("pan", false));

            assertThatThrownBy(() -> service.assertCustomFieldValueValid(PM, "pan", List.of("A", "B")))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage(code(DefinedErrorCodes.ErrorCodes.INVALID_CUSTOM_FIELD_VALUE));
        }

        @Test
        @DisplayName("rejects a plain String for a LIST field with INVALID_CUSTOM_FIELD_VALUE")
        void should_throw_invalid_value_when_list_field_given_string() {
            when(programManagerCustomFieldRepository.existsByIdAndProgramManagerId(new CustomFieldId("langs"), PM))
                    .thenReturn(true);
            when(programManagerCustomFieldRepository.findByIdAndProgramManagerId(new CustomFieldId("langs"), PM))
                    .thenReturn(listField("langs"));

            assertThatThrownBy(() -> service.assertCustomFieldValueValid(PM, "langs", "EN"))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage(code(DefinedErrorCodes.ErrorCodes.INVALID_CUSTOM_FIELD_VALUE));
        }
    }

    // ---------------------------------------------------------------- assertUniqueCustomFieldNotExistExcludingPersonId

    @Nested
    @DisplayName("assertUniqueCustomFieldNotExistExcludingPersonId")
    class AssertUniqueCustomFieldNotExistExcludingPersonId {

        @Test
        @DisplayName("rejects a unique value held by another person of the PM with CUSTOM_FIELD_VALUE_ALREADY_EXIST")
        void should_throw_already_exist_when_value_held_by_other_person() {
            ProgramManagerCustomField pan = uniqueSearchableFieldOnSk3("pan");
            when(programManagerCustomFieldRepository.findByIdAndProgramManagerId(new CustomFieldId("pan"), PM))
                    .thenReturn(pan);
            when(programManagerCustomFieldRepository.findByProgramManagerId(PM)).thenReturn(Set.of(pan));
            when(personRepository.existsByProgramManagerIdAndSearchKeyExcludingPerson(
                    "PM001", "SK3", "ABCDE1234F", "1001")).thenReturn(true);

            assertThatThrownBy(() -> service.assertUniqueCustomFieldNotExistExcludingPersonId(
                    PM, PERSON_1001, "pan", "ABCDE1234F"))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage(code(DefinedErrorCodes.ErrorCodes.CUSTOM_FIELD_VALUE_ALREADY_EXIST));
        }

        @Test
        @DisplayName("passes when the same person re-submits the value they already hold (person excluded)")
        void should_pass_when_same_person_resubmits_own_value() {
            ProgramManagerCustomField pan = uniqueSearchableFieldOnSk3("pan");
            when(programManagerCustomFieldRepository.findByIdAndProgramManagerId(new CustomFieldId("pan"), PM))
                    .thenReturn(pan);
            when(programManagerCustomFieldRepository.findByProgramManagerId(PM)).thenReturn(Set.of(pan));
            when(personRepository.existsByProgramManagerIdAndSearchKeyExcludingPerson(
                    "PM001", "SK3", "ABCDE1234F", "1001")).thenReturn(false);

            assertThatCode(() -> service.assertUniqueCustomFieldNotExistExcludingPersonId(
                    PM, PERSON_1001, "pan", "ABCDE1234F"))
                    .doesNotThrowAnyException();
            verify(personRepository).existsByProgramManagerIdAndSearchKeyExcludingPerson(
                    "PM001", "SK3", "ABCDE1234F", "1001");
            verify(personRepository, never()).existsByProgramManagerIdAndSearchKey(anyString(), anyString(), anyString());
        }

        @Test
        @DisplayName("skips the uniqueness lookup for a non-unique field")
        void should_skip_check_when_field_not_unique() {
            when(programManagerCustomFieldRepository.findByIdAndProgramManagerId(new CustomFieldId("State"), PM))
                    .thenReturn(textField("State", false));

            assertThatCode(() -> service.assertUniqueCustomFieldNotExistExcludingPersonId(
                    PM, PERSON_1001, "State", "KA"))
                    .doesNotThrowAnyException();
            verifyNoInteractions(personRepository);
            verify(programManagerCustomFieldRepository, never()).findByProgramManagerId(any());
        }
    }
}
