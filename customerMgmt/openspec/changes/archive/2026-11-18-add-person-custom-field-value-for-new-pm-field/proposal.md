## Why

When a Program Manager (PM) creates a new custom field, existing persons do not hold that key, and the person custom-field update APIs reject it with `CUSTOM_FIELD_ID_NOT_EXISTS` because they only accept keys the person already has. A PM therefore cannot supply a value for a newly created field on persons registered earlier.

## What Changes

- Creating a PM custom field keeps writing only the field definition; existing persons are not touched (lazy: the key stays absent until a value is set).
- `PUT /customField/value` (single) and `PUT /customFields` (multiple), one person per call, accept any custom field defined for the PM, whether or not the person already holds the key. A held key has its value changed; a missing key is added.
- The existence guard changes from "person holds the key" to "`(programManagerId, customFieldId)` is defined in `ProgramManagerCustomFieldRepository`". The error code stays `CUSTOM_FIELD_ID_NOT_EXISTS`, now raised when the PM has no such field.
- The value is validated against the field's data type (`TEXT`, `LIST` membership) and the existing `isUnique` check excluding the person is kept.
- The multiple API validates every field before applying any, so one invalid field rejects the whole request and no partial update is saved.
- `CustomFieldChanged` is still published after the save, and `KafkaCustomFieldChangedListener` still updates the search key (SK) values for searchable fields. No change to the listener's contract.
- Out of scope: bulk update across persons, default-value backfill on field creation, any change to the mandatory-at-registration rule.

## Capabilities

### New Capabilities
- `person-custom-field-value`: setting, adding or changing the value of a PM-defined custom field on an existing person, including validation, uniqueness and search-key propagation.

### Modified Capabilities
<!-- None: openspec/specs/ is empty, so there is no existing spec to modify. -->

## Impact

- Code: `PersonApplicationServices.updateCustomField` and `updateCustomFields`, `PersonCustomFieldService`, `CustomFieldServices` (data-type validation on the update path), `PersonWebServices` (endpoints unchanged).
- APIs: request and response shapes are unchanged. Behaviour changes for a PM-defined field the person does not hold (now accepted instead of rejected).
- Events and messaging: `CustomFieldChanged` and `SearchKeyChanged` unchanged; see design for open points on the listener.
- Open points to settle in design: whether `NotificationPublisher` publishes inside the transaction, how non-searchable fields behave in the listener (retry and DLT noise), `LIST` value to SK string handling, and uniqueness for unique fields that are not searchable.
