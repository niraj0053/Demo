## 🎯 Application Layer

### 📁 application/KYC/Person

#### 📦 PersonApplicationServices

##### ⚙️ updateCustomField
- **✅ Validation**
  - Replace `customFields.containsKey` guard with PM-defined check via `customFieldServices.getCustomFieldDataType`; undefined → `CUSTOM_FIELD_ID_NOT_EXISTS`
  - `customFieldServices.validateField(fieldId, value, definition)`; mismatch → `INVALID_CUSTOM_FIELD_VALUE`
  - Keep `assertUniqueCustomFieldNotExistExcludingPersonId`
- **🧩 Domain logic**
  - `person.changeCustomField` adds key if absent, replaces if held
- **💾 Persistence**
  - `aPersonRepository.save(person)`
- **📣 Events**
  - `CustomFieldChanged` via `aNotificationPublisher.publish`

##### ⚙️ updateCustomFields
- **✅ Validation**
  - Loop 1: per entry, PM-defined check + `validateField` + unique-excluding-person; fail fast, nothing applied
  - Drop `customFields.containsKey` guard
- **🧩 Domain logic**
  - Loop 2: apply every entry on one `Person` instance
- **💾 Persistence**
  - Load person once, single `save` after loop
- **📣 Events**
  - One `CustomFieldChanged` per entry, after the save

## 🧠 Domain Layer

### 📁 domain/model/KYC

#### 📦 CustomFieldServices

##### ⚙️ getCustomFieldDataType
- **✅ Validation**
  - Confirm undefined field raises PM-defined error; `findByIdAndProgramManagerId` deserialises a null JSON, so check `existsByIdAndProgramManagerId` first
- **↩️ Returns**
  - `ProgramManagerCustomField` definition

##### ⚙️ validateField
- **✅ Validation**
  - Reused unchanged: TEXT needs String, LIST needs List of String

### 📁 domain/model/KYC/Person

#### 📦 PersonCustomFieldService

##### ⚙️ assertCustomFieldDefined
- **✅ Validation**
  - `programManagerCustomFieldRepository.existsByIdAndProgramManagerId` false → `CUSTOM_FIELD_ID_NOT_EXISTS`

##### ⚙️ assertUniqueCustomFieldNotExistExcludingPersonId
- **✅ Validation**
  - Verify behaviour when `isUnique` field has no search key mapping (`getSearchKeysValues` returns empty so check is skipped); decide fail-or-document

#### 📦 Person

##### ⚙️ changeCustomField
- **🧩 Domain logic**
  - No change; `customFields.put` already adds or replaces

## 🔌 Ports/Adapters Layer

### 📁 ports/adapter/messaging/kafka

#### 📦 KafkaCustomFieldChangedListener

##### ⚙️ listenCustomFeild
- **🧩 Domain logic**
  - Verify `JDBCNotificationPublisher` writes event in the same transaction as the save so `updateSearchKey` `containsKey` holds
  - Non-searchable field throws `CUSTOM_FIELD_ID_NOT_SEARCHABLE` into retry/DLT; decide: skip publish for non-searchable fields or leave as is
  - LIST value arrives via `eventStringValue`; confirm SK string form
