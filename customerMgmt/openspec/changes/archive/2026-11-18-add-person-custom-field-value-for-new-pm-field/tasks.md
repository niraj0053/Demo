## 1. Verify open points (design)

- [x] 1.1 Confirm `JDBCNotificationPublisher` stores the event in the same transaction as the person save, so `updateSearchKey` `containsKey` holds when the listener runs. Confirmed: `publish` only saves the serialized notification through `NotificationRepository` (outbox row, same `@Transactional` unit as the person save); Kafka delivery is after commit.
- [x] 1.2 Confirm `getCustomFieldDataType` / `findByIdAndProgramManagerId` behaviour for an undefined field (null JSON deserialise) and settle on `existsByIdAndProgramManagerId` for the guard. Finding: `JDBCQueryExecutor.find` uses `queryForObject`, which throws on no row and is rewrapped as `JDBCQueryExecutionException`, so the null check in `getCustomFieldDataType` never fires. Decision: guard with `existsByIdAndProgramManagerId` (new `assertCustomFieldDefined`), then load the definition.
- [x] 1.3 Check how a `LIST` value reaches the SK via `eventStringValue` in `KafkaCustomFieldChangedListener`; record the decision. Decision: unchanged. The SK is written from the value's string form (`getSearchKeysValues` uses `toString()`), the same as registration; no new handling in this change.
- [x] 1.4 Check uniqueness for an `isUnique` field with no search key mapping (`getSearchKeysValues` empty); decide fail or document. Finding: `getCustomFieldToSearchKeyMapping` includes only searchable fields and `ProgramManagerCustomField` does not force unique to imply searchable, so a unique non-searchable field is not checked. Decision: document, same as registration; not changed here. Superseded: change `require-searchable-for-unique-custom-field` now rejects unique + not searchable at field creation, so every unique field has an SK and this check can no longer be skipped for new fields.
- [x] 1.5 Decide whether to skip the search-key step for non-searchable fields (listener throws to retry/DLT today). Decision (user): leave as is.

## 2. Domain

- [x] 2.1 `PersonCustomFieldService.assertCustomFieldDefined(programManagerId, customFieldId)`: raise `CUSTOM_FIELD_ID_NOT_EXISTS` when not defined for the PM Added with `CustomFieldServices.isDefined` (uses `existsByIdAndProgramManagerId`) and `assertCustomFieldValueValid` (defined, then `validateFieldValue`).
- [x] 2.2 Wire `ProgramManagerCustomFieldRepository` into `PersonCustomFieldService` and update `DomainServiceConfig` Not needed: lookup lives in `CustomFieldServices`, which already holds `ProgramManagerCustomFieldRepository`; no constructor or `DomainServiceConfig` change.
- [x] 2.3 Apply the decision from 1.4 in `assertUniqueCustomFieldNotExistExcludingPersonId` No code change (decision 1.4: document only).

## 3. Application

- [x] 3.1 `PersonApplicationServices.updateCustomField`: replace `containsKey` guard with `assertCustomFieldDefined`, add `customFieldServices.validateField`, keep unique-excluding-person check
- [x] 3.2 `PersonApplicationServices.updateCustomFields`: validate all entries first (defined, type, unique), then apply all on one loaded `Person`, single `save`, one `CustomFieldChanged` per entry Validates all entries first, loads the person once, applies all, one `save`, publishes the list of events.
- [x] 3.3 Apply the decision from 1.5 (non-searchable fields) if changed. No change needed.

## 4. Verification

## Unit tests
Run: `mvn -o test -Dtest='PersonCustomFieldServiceTest,CustomFieldServicesTest'` — **32 tests, all passing**.

Application services are not unit-tested in this module (domain-layer unit tests only); `PersonApplicationServices.updateCustomField` / `updateCustomFields` are covered by the integration tests below, so the planned `PersonApplicationServicesCustomFieldTest` was not written.

### `PersonCustomFieldServiceTest` — 11 tests (person-custom-field-value)
- [x] `should_pass_when_field_defined_for_pm` — passes when the field is defined for the PM (even if no person holds the key yet)
- [x] `should_throw_not_exists_when_field_not_defined` — rejects a field not defined for the PM with CUSTOM_FIELD_ID_NOT_EXISTS
- [x] `should_throw_not_exists_when_field_defined_for_other_pm_only` — rejects a field defined only under another PM with CUSTOM_FIELD_ID_NOT_EXISTS
- [x] `should_pass_when_defined_text_field_given_string` — passes for a defined TEXT field with a String value
- [x] `should_pass_when_defined_list_field_given_list` — passes for a defined LIST field with a list of Strings
- [x] `should_throw_not_exists_and_skip_definition_load_when_field_not_defined` — rejects an undefined field with CUSTOM_FIELD_ID_NOT_EXISTS before loading the definition
- [x] `should_throw_invalid_value_when_text_field_given_list` — rejects a list for a TEXT field with INVALID_CUSTOM_FIELD_VALUE
- [x] `should_throw_invalid_value_when_list_field_given_string` — rejects a plain String for a LIST field with INVALID_CUSTOM_FIELD_VALUE
- [x] `should_throw_already_exist_when_value_held_by_other_person` — rejects a unique value held by another person of the PM with CUSTOM_FIELD_VALUE_ALREADY_EXIST
- [x] `should_pass_when_same_person_resubmits_own_value` — passes when the same person re-submits the value they already hold (person excluded)
- [x] `should_skip_check_when_field_not_unique` — skips the uniqueness lookup for a non-unique field

### `CustomFieldServicesTest` — 21 tests (person-custom-field-value)
- [x] `should_return_true_when_field_defined_for_pm` — returns true when the field is defined for the PM
- [x] `should_return_false_when_field_not_defined` — returns false when the field is not defined for the PM
- [x] `should_return_false_when_field_defined_only_for_other_pm` — looks the field up scoped to the requesting PM (field of another PM is not defined)
- [x] `should_throw_when_custom_field_id_empty` — rejects an empty custom field id with CUSTOM_FIELD_ID_REQUIRED before hitting the repository
- [x] `should_pass_when_text_field_given_string` — accepts a String for a TEXT field
- [x] `should_throw_invalid_value_when_text_field_given_list` — rejects a list for a TEXT field with INVALID_CUSTOM_FIELD_VALUE
- [x] `should_pass_when_list_field_given_list_of_strings` — accepts a list of Strings for a LIST field
- [x] `should_throw_invalid_value_when_list_field_given_string` — rejects a plain String for a LIST field with INVALID_CUSTOM_FIELD_VALUE
- [x] `should_load_definition_by_id_and_pm` — loads the definition scoped to the requesting PM
- [x] `should_pass_when_text_given_string` — accepts a String for a TEXT field
- [x] `should_throw_when_text_given_list` — rejects a list for a TEXT field with INVALID_CUSTOM_FIELD_VALUE
- [x] `should_throw_when_text_given_number` — rejects a number for a TEXT field with INVALID_CUSTOM_FIELD_VALUE
- [x] `should_throw_when_text_given_null` — rejects null for a TEXT field with INVALID_CUSTOM_FIELD_VALUE
- [x] `should_pass_when_list_given_list_of_strings` — accepts a list of Strings for a LIST field
- [x] `should_throw_when_list_given_string` — rejects a plain String for a LIST field with INVALID_CUSTOM_FIELD_VALUE
- [x] `should_throw_when_list_contains_non_string` — rejects a list containing a non-String for a LIST field with INVALID_CUSTOM_FIELD_VALUE
- [x] `should_return_definition_when_found` — returns the PM's field definition when it exists
- [x] `should_throw_not_defined_when_repository_returns_null` — rejects a missing definition with CUSTOM_FIELD_NOT_DEFINED
- [x] `should_map_value_to_search_key_when_field_searchable` — maps a searchable field value to its search key (SK3)
- [x] `should_return_empty_when_field_not_searchable` — returns no search key for a non-searchable field
- [x] `should_skip_searchable_field_not_submitted` — skips a searchable field that is not in the submitted values

## Integration tests
Run: `mvn -o failsafe:integration-test -Dit.test='PersonApplicationServicesUpdateCustomField*IntegrationTest'` — **47 tests across 24 classes, all passing**. They cover both `updateCustomField` and `updateCustomFields` by category (flow, database, externalService/pmService); the planned `PersonCustomFieldValueIntegrationTest` was not written because these already cover its three scenarios.

### `PersonApplicationServicesUpdateCustomFieldAtomicityIntegrationTest` — 1 tests
- [x] `updateCustomField_whenRecordingTheEventFails_rollsBackThePersonSaveAndRecordsNoEvent` — The person holds "State" = "KA" and the update sets it to a new value whose CustomFieldChanged event cannot be writte…

### `PersonApplicationServicesUpdateCustomFieldConnectionResetIntegrationTest` — 1 tests
- [x] `updateCustomField_whenDatabaseConnectionIsCut_failsWithoutWritingAndSucceedsAfterRecovery` — The database connection is cut while "pan" is being set on a person, so the call fails with a data-access error and t…

### `PersonApplicationServicesUpdateCustomFieldConnectionTimeoutIntegrationTest` — 1 tests
- [x] `updateCustomField_whenDatabaseAnswersAfter6000ms_failsWithoutWritingAnything` — Every database round trip is delayed by 6000 ms, longer than the 2000 ms pool connection timeout and the 3 s JDBC soc…

### `PersonApplicationServicesUpdateCustomFieldEntityRollbackIntegrationTest` — 2 tests
- [x] `updateCustomField_whenFailingAfterPersonSave_restoresEveryPersonColumn` — A person with "State" = "KA" and SK3 = "pre-sk3" is captured column by column
- [x] `updateCustomField_whenCallerFailsAfterTheEventIsRecorded_outboxRowDoesNotExist` — Inside one transaction the update succeeds and records its CustomFieldChanged outbox row, whose id is read inside the…

### `PersonApplicationServicesUpdateCustomFieldTransactionRollbackIntegrationTest` — 1 tests
- [x] `updateCustomField_whenCallerFailsAfterTheWrite_personRowIsRolledBack` — Inside one transaction, "pan" = "ABCDE1234F" is added to a person holding "State" = "KA" and the caller then fails

### `PersonApplicationServicesUpdateCustomFieldPmServiceConnectionResetIntegrationTest` — 1 tests
- [x] `updateCustomField_whenPmServiceDropsTheConnection_failsAndWritesNothing` — The program-manager service drops the connection without answering

### `PersonApplicationServicesUpdateCustomFieldPmServiceConnectionTimeoutIntegrationTest` — 1 tests
- [x] `updateCustomField_whenPmServiceAnswersAfter2000ms_waitsWithoutTimeoutAndCompletes` — The program-manager service answers "true" only after 2000 ms

### `PersonApplicationServicesUpdateCustomFieldPmServiceUpstreamServerExceptionIntegrationTest` — 1 tests
- [x] `updateCustomField_whenPmServiceReturns500_failsWithServerErrorAndWritesNothing` — The program-manager service answers HTTP 500

### `PersonApplicationServicesUpdateCustomFieldEntityExistenceIntegrationTest` — 2 tests
- [x] `updateCustomField_afterAddingPan_personIsFoundByIdAndMobileWithTheNewValue` — After "pan" = "ABCDE1234F" is added to a person who held only "State" = "KA", the person still exists for its program…
- [x] `updateCustomField_existenceCheck_isFalseForUnknownPersonAndForAnotherProgramManager` — Existence checks for an unknown person id, and for a real person id asked under a different program manager, both ans…

### `PersonApplicationServicesUpdateCustomFieldEventIntegrationTest` — 4 tests
- [x] `updateCustomField_whenValueIsSet_recordsExactlyOneCustomFieldChangedEventForThatFieldAndValue` — A person without a "pan" key gets "pan" set to "ABCDE1234F"
- [x] `updateCustomField_whenFieldIsNotDefined_recordsNoEvent` — Setting a value for "pan", which the program manager has not defined, is rejected with CUSTOM_FIELD_ID_NOT_EXISTS
- [x] `updateCustomField_onSearchableFieldMappedToSk3_listenerSetsSk3ToTheNewValue` — "pan" is a searchable field mapped to SK3 and the person's SK3 starts as "na"
- [x] `updateCustomField_onNonSearchableField_savesTheValueAndChangesNoSearchKey` — "nickname" is a non-searchable field

### `PersonApplicationServicesUpdateCustomFieldHappyPathIntegrationTest` — 3 tests
- [x] `updateCustomField_whenPersonLacksNewlyDefinedPan_addsPanWithTheGivenValue` — Person 1001 was registered with "State" = "KA" before the program manager defined the TEXT field "pan", so the person…
- [x] `updateCustomField_whenPersonHoldsState_replacesStateValue` — The person already holds "State" = "KA" and "pan" = "ABCDE1234F"
- [x] `updateCustomField_whenSamePersonResubmitsItsOwnUniqueValue_succeeds` — "pan" is unique and searchable (mapped to SK3), and the person already holds "ABCDE1234F" in both the custom field an…

### `PersonApplicationServicesUpdateCustomFieldNegativeScenarioIntegrationTest` — 6 tests
- [x] `updateCustomField_withFieldNotDefinedForPm_isRejectedAndPersonIsUnchanged` — The program manager has defined only "State", and the request names "pan"
- [x] `updateCustomField_withFieldDefinedOnlyForAnotherPm_isRejectedAndPersonIsUnchanged` — "pan" is defined, but only under another program manager
- [x] `updateCustomField_whenPmIsNotActive_isRejectedWithPmNotActive` — The program-manager service reports the PM as not active ("false")
- [x] `updateCustomField_whenPersonDoesNotExistForPm_isRejectedWithPersonIdNotExists` — The request names a person id that does not exist for the program manager
- [x] `updateCustomField_withPlainStringForListField_isRejectedWithInvalidCustomFieldValue` — "State" is a LIST field, which requires a list of strings, and the request sets it to the plain string "MH"
- [x] `updateCustomField_withUniqueValueHeldByAnotherPerson_isRejectedWithValueAlreadyExist` — "pan" is a unique field (searchable on SK3) and another person of the same program manager already holds "ABCDE1234F"

### `PersonApplicationServicesUpdateCustomFieldsAtomicityIntegrationTest` — 1 tests
- [x] `updateCustomFields_whenRecordingTheSecondEventFails_rollsBackThePersonSaveAndTheFirstEvent` — One request sets "pan" and "city"; the person is saved once with both values and the first event is written, but the…

### `PersonApplicationServicesUpdateCustomFieldsConnectionResetIntegrationTest` — 1 tests
- [x] `updateCustomFields_whenDatabaseConnectionIsCut_failsWithoutWritingAndSucceedsAfterRecovery` — The database connection is cut while "pan" and "city" are being set on a person, so the request fails with a data-acc…

### `PersonApplicationServicesUpdateCustomFieldsConnectionTimeoutIntegrationTest` — 1 tests
- [x] `updateCustomFields_whenDatabaseAnswersAfter6000ms_failsWithoutWritingAnything` — Every database round trip is delayed by 6000 ms, longer than the 2000 ms pool connection timeout and the 3 s JDBC soc…

### `PersonApplicationServicesUpdateCustomFieldsEntityRollbackIntegrationTest` — 2 tests
- [x] `updateCustomFields_whenFailingAfterPersonSave_restoresEveryPersonColumn` — A person with "State" = ["KA"], "city" = "Bengaluru" and SK2 = "pre-sk2" is captured column by column
- [x] `updateCustomFields_whenCallerFailsAfterTheEventsAreRecorded_noOutboxRowExists` — Inside one transaction a request sets "State" and "city", recording two CustomFieldChanged outbox rows whose ids are…

### `PersonApplicationServicesUpdateCustomFieldsTransactionRollbackIntegrationTest` — 1 tests
- [x] `updateCustomFields_whenCallerFailsAfterTheWrite_personRowIsRolledBack` — Inside one transaction a request sets "pan" = "ABCDE1234F" and "city" = "Mysuru" on a person holding "city" = "Bengal…

### `PersonApplicationServicesUpdateCustomFieldsPmServiceConnectionResetIntegrationTest` — 1 tests
- [x] `updateCustomFields_whenPmServiceDropsTheConnection_failsAndWritesNothing` — The program-manager service drops the connection without answering

### `PersonApplicationServicesUpdateCustomFieldsPmServiceConnectionTimeoutIntegrationTest` — 1 tests
- [x] `updateCustomFields_whenPmServiceAnswersAfter2000ms_waitsWithoutTimeoutAndCompletes` — The program-manager service answers "true" only after 2000 ms

### `PersonApplicationServicesUpdateCustomFieldsPmServiceUpstreamServerExceptionIntegrationTest` — 1 tests
- [x] `updateCustomFields_whenPmServiceReturns500_failsWithServerErrorAndWritesNothing` — The program-manager service answers HTTP 500

### `PersonApplicationServicesUpdateCustomFieldsEntityExistenceIntegrationTest` — 2 tests
- [x] `updateCustomFields_afterSettingTwoFields_personIsFoundByIdAndMobileWithBothValues` — After one request sets "pan" = "ABCDE1234F" and "State" = ["KA", "MH"] on a person who held only "State" = ["KA"], th…
- [x] `updateCustomFields_existenceCheck_isFalseForUnknownPersonAndForAnotherProgramManager` — Existence checks for an unknown person id, and for a real person id asked under a different program manager, both ans…

### `PersonApplicationServicesUpdateCustomFieldsEventIntegrationTest` — 3 tests
- [x] `updateCustomFields_withTwoEntries_recordsOneCustomFieldChangedEventPerEntry` — One request sets "pan" = "ABCDE1234F" and "city" = "Mysuru" on a person
- [x] `updateCustomFields_whenOneEntryIsInvalid_recordsNoEvent` — One request sets a valid "pan" and an undefined field "ghost"
- [x] `updateCustomFields_withSearchableAndNonSearchableEntries_listenerUpdatesOnlyTheMappedSearchKey` — One request sets the searchable "pan" (mapped to SK3) to "ABCDE1234F" and the non-searchable "State" to ["KA", "MH"]

### `PersonApplicationServicesUpdateCustomFieldsHappyPathIntegrationTest` — 2 tests
- [x] `updateCustomFields_withNewPanAndHeldListState_savesBothValuesOnThePerson` — The person holds the LIST field "State" = ["KA"] and does not hold the newly defined TEXT field "pan"
- [x] `updateCustomFields_whenSamePersonResubmitsItsOwnUniqueValue_succeeds` — "pan" is unique and searchable on SK3 and the person already holds "ABCDE1234F" there

### `PersonApplicationServicesUpdateCustomFieldsNegativeScenarioIntegrationTest` — 7 tests
- [x] `updateCustomFields_withOneUndefinedField_isRejectedAndAppliesNoEntry` — The request sets the valid, defined "pan" first and then "ghost", which the program manager has not defined
- [x] `updateCustomFields_withListValueForTextField_isRejectedWithInvalidCustomFieldValueAndAppliesNoEntry` — The request sets a valid "pan" and gives the TEXT field "city" a list value ["Mysuru"]
- [x] `updateCustomFields_withPlainStringForListField_isRejectedWithInvalidCustomFieldValueAndAppliesNoEntry` — The LIST field "State" is given the plain string "MH" in a request that also sets a valid "pan"
- [x] `updateCustomFields_withFieldDefinedOnlyForAnotherPm_isRejectedAndPersonIsUnchanged` — "pan" is defined only under another program manager
- [x] `updateCustomFields_withUniqueValueHeldByAnotherPerson_isRejectedAndAppliesNoEntry` — The unique field "pan" (searchable on SK3) already holds "ABCDE1234F" on another person of the same program manager
- [x] `updateCustomFields_whenPmIsNotActive_isRejectedWithPmNotActive` — The program-manager service reports the PM as not active
- [x] `updateCustomFields_whenPersonDoesNotExistForPm_isRejectedWithPersonIdNotExists` — The request names a person id that does not exist for the program manager


## Runtime verification (deferred)
- [ ] Call both PUT endpoints against a running service for an existing person with a newly created field and confirm SK values

## 5. Coverage

- [x] 5.1 Run the `code-coverage` agent (or `/iwallet.coverage customerMgmt --all --change add-person-custom-field-value-for-new-pm-field`) FIRST — unit AND integration tiers, scoped to `PersonApplicationServices`, `PersonCustomFieldService`, `CustomFieldServices`. Record line/branch coverage, pass/fail counts, and risk-ranked gaps per changed file.
- [x] 5.2 For every uncovered line or branch inside the changed code, add a test (and list it above) or record why it is deliberately not covered
- [x] 5.3 Re-run the unit and integration test commands above and confirm all pass
- [x] 5.4 Write the complete test report: totals, final line/branch coverage per changed file, and the disposition of every gap

### Test and coverage report
- Unit: 32 passing (`PersonCustomFieldServiceTest` 11, `CustomFieldServicesTest` 21). Full unit tier: 52 run, 48 pass, 4 error. The 4 errors are `CustomerApplicationServicesTest`, `KYCApplicationServicesTest`, `PersonApplicationServicesTest`, `MerchantApplicationServicesTest` (Spring context, no `NamedParameterJdbcTemplate` bean, no DB); not touched by this change.
- Integration: 47 passing in the 24 `PersonApplicationServicesUpdateCustomField*IntegrationTest` classes. The coverage run executed 60 integration tests, all passing; the other 13 are the `ProgramManagerCustomFieldApplicationServicesCreate*` tests (including the 2 added by `require-searchable-for-unique-custom-field`).
- Coverage of the changed hunks (unit + integration merged): `PersonApplicationServices` (`updateCustomField`, `updateCustomFields`) 20/20 lines, 4/4 branches; `PersonCustomFieldService` (`assertCustomFieldDefined`, `assertCustomFieldValueValid`) 7/7 lines; `CustomFieldServices` (`isDefined`, `validateFieldValue`) 4/4 lines. Total 31/31 lines, 4/4 branches.
- Gaps: none inside the changed code, so no tests were added for coverage.
- Caveat: JaCoCo shows execution, not assertions. The failure paths (`CUSTOM_FIELD_ID_NOT_EXISTS`, `INVALID_CUSTOM_FIELD_VALUE`, `CUSTOM_FIELD_VALUE_ALREADY_EXIST`) live in callees; the unit tests and ITs listed above are named and described as rejecting with those codes, but each assertion was not re-read individually here.
- Coverage workbook: `coverage/reports/customerMgmt/20261105-151023-06f8ecf8-change-add-person-custom-field-value-for-new-pm-field/coverage-customerMgmt-add-person-custom-field-value-for-new-pm-field.xlsx`.

## 6. Build

- [x] 6.1 Build the service and docker image: `./build.sh` (optionally `./build.sh <docker-repository>`; defaults to `ewallet`). Note: `./build.sh` stops and removes the running `customermgmt` container and prunes dangling images.

## 7. Release

- [ ] 7.1 Archive the change (moves it to `openspec/changes/archive/`) and commit with a message referencing the archived change name
- [ ] 7.2 Push the feature branch to `origin`: `git push -u origin add-person-custom-field-value-for-new-pm-field`
- [ ] 7.3 Ask the user whether to raise a PR. If yes, open it against `main` via the `github` MCP server (`create_pull_request`) and report the URL. If no, stop and report the pushed branch
