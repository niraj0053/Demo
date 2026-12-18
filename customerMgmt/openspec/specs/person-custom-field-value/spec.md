# person-custom-field-value Specification

## Purpose
Let a Program Manager set values of PM-defined custom fields on existing persons, including fields created after the person was registered, with data-type validation, uniqueness enforcement and search-key propagation.

## Requirements

### Requirement: Creating a PM custom field does not modify existing persons
The system SHALL store only the field definition when a Program Manager creates a custom field. Existing persons SHALL NOT receive the key or any default value.

#### Scenario: New field created
- **WHEN** a PM creates a custom field `pan`
- **THEN** only the `ProgramManagerCustomField` definition is saved
- **AND** no existing person's `customFields` contains `pan`

### Requirement: Set value of a PM-defined custom field on an existing person
The system SHALL allow the value of any custom field defined for the PM to be set on an existing person, one person per request, whether or not the person already holds the key. If the person holds the key the value SHALL be changed; otherwise the key SHALL be added.

#### Scenario: Add value for a newly created field
- **WHEN** the PM has defined `pan` and person 1001 has no `pan` key and `PUT /customField/value` is called with `pan` = `ABCDE1234F`
- **THEN** person 1001's `customFields` contains `pan` = `ABCDE1234F`
- **AND** the request succeeds with HTTP 200

#### Scenario: Change value of an existing field
- **WHEN** person 1001 holds `State` and `PUT /customField/value` is called with a new valid `State` value
- **THEN** person 1001's `State` value is replaced

#### Scenario: Field not defined for the PM
- **WHEN** the request names a `customFieldId` that is not defined for the PM
- **THEN** the system rejects it with `CUSTOM_FIELD_ID_NOT_EXISTS`
- **AND** the person is not modified

#### Scenario: Field defined for a different PM
- **WHEN** the field exists only under another PM
- **THEN** the system rejects it with `CUSTOM_FIELD_ID_NOT_EXISTS`

#### Scenario: PM not active or person not found
- **WHEN** the PM is not active or the person does not exist for the PM
- **THEN** the system rejects it with `PM_NOT_ACTIVE` or `PERSON_ID_NOT_EXISTS` respectively

### Requirement: Set multiple custom field values for one person atomically
The system SHALL accept several custom field values for one person in `PUT /customFields`. The system SHALL validate every entry before applying any, so that one invalid entry rejects the whole request and the person is left unchanged.

#### Scenario: Mix of new and existing fields
- **WHEN** the request sets `pan` (not yet held) and `State` (held), both defined for the PM and valid
- **THEN** both values are saved on the person in one save

#### Scenario: One entry invalid
- **WHEN** one entry names an undefined field or has an invalid value
- **THEN** the request is rejected and no entry is applied

### Requirement: Validate value against field data type
The system SHALL reject a value that does not match the field's data type with `INVALID_CUSTOM_FIELD_VALUE`: `TEXT` requires a String, `LIST` requires a list of Strings.

#### Scenario: TEXT field given a list
- **WHEN** a `TEXT` field is set with a list value
- **THEN** the system rejects it with `INVALID_CUSTOM_FIELD_VALUE`

#### Scenario: LIST field given a string
- **WHEN** a `LIST` field is set with a plain String
- **THEN** the system rejects it with `INVALID_CUSTOM_FIELD_VALUE`

### Requirement: Enforce uniqueness excluding the person
The system SHALL reject a value for an `isUnique` field when another person of the same PM already holds it, and SHALL NOT count the person being updated.

#### Scenario: Duplicate value on another person
- **WHEN** `isUnique` field `pan` is set to a value held by another person of the PM
- **THEN** the system rejects it with `CUSTOM_FIELD_VALUE_ALREADY_EXIST`

#### Scenario: Same value re-submitted for the same person
- **WHEN** the person re-submits the value they already hold
- **THEN** the request succeeds

### Requirement: Propagate to search keys
After saving, the system SHALL publish `CustomFieldChanged`, and for a searchable field the search key listener SHALL set the mapped search key (SKn) to the new value.

#### Scenario: Searchable field set
- **WHEN** a searchable field mapped to `SK3` is set on a person
- **THEN** `CustomFieldChanged` is published after the person is saved
- **AND** the person's `SK3` is updated to the new value

#### Scenario: Non-searchable field set
- **WHEN** a non-searchable field is set on a person
- **THEN** the custom field value is saved
- **AND** no search key is changed
