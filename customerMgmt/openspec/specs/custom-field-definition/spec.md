# custom-field-definition Specification

## Purpose
Rules governing Program Manager custom field definitions: a unique field must be searchable and cannot be a LIST, and templates copied to a new PM follow the same rules.

## Requirements

### Requirement: Unique custom field must be searchable
The system SHALL reject the definition of a custom field, global or Program Manager level, when `isUnique` is true and `isSearchable` is false, with error code `UNIQUE_FIELD_MUST_BE_SEARCHABLE`.

#### Scenario: Unique and searchable global field
- **WHEN** a global custom field is created with `isUnique = true`, `isSearchable = true`, `dataType = TEXT`
- **THEN** the field is saved

#### Scenario: Unique but not searchable global field
- **WHEN** a global custom field is created with `isUnique = true` and `isSearchable = false`
- **THEN** the request is rejected with `UNIQUE_FIELD_MUST_BE_SEARCHABLE`
- **AND** nothing is saved and no event is published

#### Scenario: Unique and searchable PM field
- **WHEN** a PM custom field is created with `isUnique = true`, `isSearchable = true`, `dataType = TEXT`
- **THEN** the field is saved with an assigned search key (SK1..SK8)

#### Scenario: Unique but not searchable PM field
- **WHEN** a PM custom field is created with `isUnique = true` and `isSearchable = false`
- **THEN** the request is rejected with `UNIQUE_FIELD_MUST_BE_SEARCHABLE`
- **AND** nothing is saved and no event is published

#### Scenario: Not unique, searchable is optional
- **WHEN** a custom field is created with `isUnique = false` and `isSearchable` is true or false
- **THEN** the field is saved
- **AND** a search key is assigned only when `isSearchable` is true

### Requirement: Unique custom field cannot be a LIST
The system SHALL reject a custom field, global or PM level, with `dataType = LIST` and `isUnique = true` using error code `LIST_CUSTOM_FIELD_CAN_NOT_BE_UNIQUE`, whatever the value of `isSearchable`. A LIST cannot be searchable, so it cannot satisfy the unique-requires-searchable rule.

#### Scenario: Unique LIST field, not searchable
- **WHEN** a custom field is created with `dataType = LIST`, `isUnique = true`, `isSearchable = false`
- **THEN** the request is rejected with `LIST_CUSTOM_FIELD_CAN_NOT_BE_UNIQUE`
- **AND** nothing is saved and no event is published

#### Scenario: Unique LIST field, searchable
- **WHEN** a custom field is created with `dataType = LIST`, `isUnique = true`, `isSearchable = true`
- **THEN** the request is rejected with `LIST_CUSTOM_FIELD_CAN_NOT_BE_UNIQUE`, not with a search-key or searchable-flag error
- **AND** the same code is returned for the global field and the PM field
- **AND** nothing is saved and no event is published

#### Scenario: Non-unique, non-searchable LIST field
- **WHEN** a custom field is created with `dataType = LIST`, `isUnique = false`, `isSearchable = false`
- **THEN** the field is saved

### Requirement: Templates copied to a new PM follow the same rule
The system SHALL apply the unique-requires-searchable rule to every global template copied into a Program Manager when `ProgramManagerAdded` is handled.

#### Scenario: Valid templates copied
- **WHEN** a PM is added and every global template is either not unique or both unique and searchable
- **THEN** each template is saved as a PM custom field

#### Scenario: Invalid template cannot exist
- **WHEN** a global template is created as unique and not searchable
- **THEN** it is rejected at template creation, so it never reaches a PM
