## Why

A custom field can today be defined as `isUnique = true` and `isSearchable = false`, and in that case duplicates are silently accepted. Uniqueness is checked through the person's search-key (SK) columns, and only searchable fields get an SK (`mappedSearchKey = NA` otherwise). For a unique, non-searchable field the SK lookup returns an empty map, the uniqueness loop never runs, and a second person with the same value is saved. A PM believes the field is unique when it is not.

## What Changes

- A custom field with `isUnique = true` MUST also have `isSearchable = true`. Defining a unique, non-searchable field is rejected with a new error code `UNIQUE_FIELD_MUST_BE_SEARCHABLE`.
- The rule applies to both the global template (`CustomField`) and the Program Manager field (`ProgramManagerCustomField`), so a bad template can never be copied into a PM by `addCustomField`.
- `isSearchable` stays optional when `isUnique = false`.
- Only `TEXT` fields can be searchable (existing rule, unchanged). Together with the new rule, a `LIST` field can no longer be unique.
- A `LIST` field with `isUnique = true` is rejected with its own error code `LIST_CUSTOM_FIELD_CAN_NOT_BE_UNIQUE`, checked before the searchable rules. Without it, a user told "unique must be searchable" would set both flags and hit an unrelated search-key error. `CustomField` runs this check before `setIsSearchable`, so both levels report the same code.
- No change to registration, update, search or the Kafka listener. Their uniqueness checks already work for any unique field that has an SK, and after this change every unique field has one.
- No schema or data change. The flags live inside the JSON `custom_field` column and the error code is an enum entry.
- Out of scope: fixing existing rows such as a unique, non-searchable PM field already stored , a unique index on the SK columns to close the check-then-insert race, and the non-deterministic SK choice in `assignKeys`.

## Capabilities

### New Capabilities
- `custom-field-definition`: validation rules for defining a global or PM custom field, covering the relationship between `isUnique`, `isSearchable` and `dataType`.

### Modified Capabilities
<!-- None: openspec/specs/ is empty, so there is no existing spec to modify. -->

## Impact

- Code: `CustomField.java`, `ProgramManagerCustomField.java`, `DefinedErrorCodes.java`.
- APIs: `POST` create custom field and create PM custom field now return `UNIQUE_FIELD_MUST_BE_SEARCHABLE` for `isUnique = true, isSearchable = false`, and `LIST_CUSTOM_FIELD_CAN_NOT_BE_UNIQUE` for a `LIST` field with `isUnique = true`.
- Events and messaging: the `ProgramManagerAdded` listener copies templates through `create`, so it inherits the rule; with the current templates there is no effect.
- Related change: resolves the open point on non-searchable unique fields in `add-person-custom-field-value-for-new-pm-field` (`design.md`, `assertUniqueCustomFieldNotExistExcludingPersonId`).
