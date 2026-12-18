## 1. Error code

- [x] 1.1 Add `UNIQUE_FIELD_MUST_BE_SEARCHABLE` and `LIST_CUSTOM_FIELD_CAN_NOT_BE_UNIQUE` to `DefinedErrorCodes.ErrorCodes`, next to `IS_UNIQUE_FLAG_IS_REQUIRED`
- [x] 1.2 Check whether error codes are also registered outside the enum (message file, boot/error-code script); add the new codes there if so

## 2. Domain rule

- [x] 2.1 `CustomField`: add private `assertUniqueAllowedForDataType(isUnique)` (LIST + `Boolean.TRUE.equals(isUnique)` → `LIST_CUSTOM_FIELD_CAN_NOT_BE_UNIQUE`) and call it right after `setDataType`, before `isSearchScopeValid` and `setIsSearchable`
- [x] 2.2 `ProgramManagerCustomField`: same private method and same call position (after the final `setDataType`)
- [x] 2.3 `CustomField.setIsUnique`: after the null check, assert `!isUnique || this.isSearchable` → `UNIQUE_FIELD_MUST_BE_SEARCHABLE`
- [x] 2.4 `ProgramManagerCustomField.setIsUnique`: same assertion, before `assignSearchKey` runs
- [x] 2.5 Confirm `setIsSearchable` still runs before `setIsUnique` in both constructors

## 3. Existing callers and fixtures

- [x] 3.1 Search `src/test` (stubs, fixtures, integration tests) and Postman/boot collections for fields created with `isUnique = true` and `isSearchable = false`; change them to a valid combination
- [x] 3.2 Confirm the global templates `UAN`, `UAN1` (both unique and searchable) still pass `addCustomField` for a new PM

## 4. Verification

## Unit tests
Run: `mvn -o test -Dtest='CustomFieldTest,ProgramManagerCustomFieldTest'` — **14 tests, all passing**.

### `CustomFieldTest` — 7 tests (custom-field-definition)
- [x] `create_uniqueAndSearchableText_succeeds` — unique + searchable TEXT is saved
- [x] `create_uniqueAndNotSearchable_throwsUniqueFieldMustBeSearchable` — unique + not searchable is rejected with the new code
- [x] `create_notUniqueAndSearchable_succeeds` — not unique + searchable is saved
- [x] `create_notUniqueAndNotSearchable_succeeds` — plain field is saved
- [x] `create_uniqueListNotSearchable_throwsListCanNotBeUnique` — unique LIST, not searchable, is rejected with `LIST_CUSTOM_FIELD_CAN_NOT_BE_UNIQUE`
- [x] `create_uniqueListSearchable_throwsListCanNotBeUnique` — unique LIST, searchable, gets the same code, not the searchable-flag error
- [x] `create_nonUniqueNonSearchableList_succeeds` — non-unique, non-searchable LIST is saved

### `ProgramManagerCustomFieldTest` — 7 tests (custom-field-definition)
- [x] `create_uniqueAndSearchableText_assignsSearchKey` — unique + searchable TEXT gets an SK
- [x] `create_uniqueAndNotSearchable_throwsUniqueFieldMustBeSearchable` — unique + not searchable is rejected with the new code
- [x] `create_notUniqueSearchable_assignsSearchKey` — not unique + searchable gets an SK
- [x] `create_notUniqueNotSearchable_mapsToNA` — not unique + not searchable gets `NA`
- [x] `create_uniqueListNotSearchable_throwsListCanNotBeUnique` — unique LIST, not searchable, is rejected with `LIST_CUSTOM_FIELD_CAN_NOT_BE_UNIQUE`
- [x] `create_uniqueListSearchable_throwsListCanNotBeUnique` — unique LIST, searchable, gets the same code, not `INVALID_SEARCH_KEY_DATA_TYPE`
- [x] `create_nonUniqueNonSearchableList_succeeds` — non-unique, non-searchable LIST is saved

## Integration tests
Run: `mvn -o failsafe:integration-test -Dit.test='ProgramManagerCustomFieldApplicationServicesCreateUniqueNotSearchableIntegrationTest'` — **2 tests, passing**.

### `ProgramManagerCustomFieldApplicationServicesCreateUniqueNotSearchableIntegrationTest` — 2 tests (custom-field-definition)
- [x] `create_uniqueNotSearchable_isRejectedAndNothingSaved` — `create` with unique + not searchable returns `UNIQUE_FIELD_MUST_BE_SEARCHABLE`, no row in `programManagerCustomFieldRepository`, no event published
- [x] `create_uniqueList_isRejectedAndNothingSaved` — `create` of a unique LIST returns `LIST_CUSTOM_FIELD_CAN_NOT_BE_UNIQUE`, no row in `programManagerCustomFieldRepository`, no event published

## Runtime verification (deferred)
- [ ] Create a unique, non-searchable field through the API and expect `UNIQUE_FIELD_MUST_BE_SEARCHABLE`
- [ ] Register two persons with the same value in a unique searchable field and expect `CUSTOM_FIELD_VALUE_ALREADY_EXIST`
- [ ] Add a new PM and confirm `UAN` and `UAN1` are copied

## 5. Coverage

- [x] 5.1 Run the `code-coverage` agent (or `/iwallet.coverage customerMgmt --all --change require-searchable-for-unique-custom-field`) FIRST — unit AND integration tiers, scoped to `CustomField.java`, `ProgramManagerCustomField.java` and `DefinedErrorCodes.java`. Record line/branch coverage, pass/fail counts, and risk-ranked gaps per changed file.
- [x] 5.2 For every uncovered line or branch inside the changed code, add a unit or integration test (and list it in the sections above) or record why it is deliberately not covered. Do not close this task with unexplained gaps.
- [x] 5.3 Re-run the unit test command and the integration test command from above to confirm every test passes.
- [x] 5.4 Write the complete test report: total unit/integration tests run and passing, final line/branch coverage per changed file, and the disposition of every gap the agent found.

### Test and coverage report
- Unit: 14 new tests (`CustomFieldTest` 7, `ProgramManagerCustomFieldTest` 7), all passing. Existing `CustomFieldServicesTest` and `PersonCustomFieldServiceTest` still pass. Full unit tier: 52 run, 48 pass, 4 error. The 4 errors are `CustomerApplicationServicesTest`, `KYCApplicationServicesTest`, `PersonApplicationServicesTest`, `MerchantApplicationServicesTest` (Spring context, no `NamedParameterJdbcTemplate` bean, no DB); not touched by this change.
- Integration: 2 new tests passing; 59 related ITs (`ProgramManagerCustomFieldApplicationServicesCreate*`, `PersonApplicationServicesUpdateCustomField*`) passing, 0 failures.
- Coverage of changed lines (unit + integration merged): `CustomField.java` 9/9 lines, 8/8 branches; `ProgramManagerCustomField.java` 9/9 lines, 8/8 branches; `DefinedErrorCodes.java` 3/3 lines (enum constants, executed at class load).
- Gap 1 (integration tier only, `ProgramManagerCustomField.java` L197, LIST + unique branch): closed by adding `create_uniqueList_isRejectedAndNothingSaved`.
- Gap 2 (integration tier only, `CustomField.java` global template has no integration coverage): deliberately not added. No integration test infrastructure exists for `CustomFieldApplicationServices` in this module; every branch is covered by `CustomFieldTest` (unit).
- Coverage workbook: `coverage/reports/customerMgmt/20261105-112831-06f8ecf8-change-require-searchable-for-unique-custom-field/coverage-customerMgmt-require-searchable-for-unique-custom-field.xlsx`. The gap-closing test was added after that run, so the workbook shows the LIST + unique integration branch as missed.

## 6. Build

- [x] 6.1 Build the service and docker image: `./build.sh` (optionally `./build.sh <docker-repository>`; defaults to `ewallet`). Note: `./build.sh` stops and removes the running `customermgmt` container and prunes dangling images.

## 7. Release

- [ ] 7.1 Archive the change (moves it to `openspec/changes/archive/`) and commit with a message referencing the archived change name.
- [ ] 7.2 Push the branch to `origin`: `git push -u origin add-person-custom-field-value-for-new-pm-field`. This branch is shared with `add-person-custom-field-value-for-new-pm-field` by the user's decision, so commit only this change's files.
- [ ] 7.3 Ask the user whether to raise a PR. If yes, open it against `main` via the `github` MCP server (`create_pull_request`) and report the URL. If no, stop and report the pushed branch.
