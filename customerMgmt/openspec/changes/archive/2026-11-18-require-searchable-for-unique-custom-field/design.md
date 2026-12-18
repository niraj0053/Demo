## 🧠 Domain Layer

### 📁 domain/model/KYC/CustomFields

#### 📦 CustomField

##### ⚙️ CustomField (constructor)

- **🧩 Domain logic**
  - call `assertUniqueAllowedForDataType(isUnique)` right after `setDataType(dataType)`, before `isSearchScopeValid` and `setIsSearchable`
  - reorder needed so LIST + unique + searchable reports the LIST error, not the existing `INVALID_SEARCHABLE_FLAG_FOR_LIST_DATA_TYPE`

##### ⚙️ assertUniqueAllowedForDataType (new, private)

- **✅ Validation**
  - `dataType == LIST && Boolean.TRUE.equals(isUnique)` → `LIST_CUSTOM_FIELD_CAN_NOT_BE_UNIQUE`
  - null `isUnique` is skipped here; `setIsUnique` raises `IS_UNIQUE_FLAG_IS_REQUIRED`

##### ⚙️ setIsUnique

- **✅ Validation**
  - `isUnique` not null → `IS_UNIQUE_FLAG_IS_REQUIRED` (existing)
  - `isUnique == true` requires `this.isSearchable == true` → `UNIQUE_FIELD_MUST_BE_SEARCHABLE`
  - rely on constructor order: `setIsSearchable` runs before `setIsUnique`, so `this.isSearchable` is set
- **🧩 Domain logic**
  - assign `this.isUnique = isUnique` after both checks

### 📁 domain/model/KYC/CustomFields/ProgramManager

#### 📦 ProgramManagerCustomField

##### ⚙️ ProgramManagerCustomField (constructor)

- **🧩 Domain logic**
  - call `assertUniqueAllowedForDataType(isUnique)` right after the final `setDataType(dataType)`, before `isSearchScopeValid`, for the same order as `CustomField`

##### ⚙️ assertUniqueAllowedForDataType (new, private)

- **✅ Validation**
  - `dataType == LIST && Boolean.TRUE.equals(isUnique)` → `LIST_CUSTOM_FIELD_CAN_NOT_BE_UNIQUE`
  - null `isUnique` is skipped here; `setIsUnique` raises `IS_UNIQUE_FLAG_IS_REQUIRED`

##### ⚙️ setIsUnique

- **✅ Validation**
  - `isUnique` not null → `IS_UNIQUE_FLAG_IS_REQUIRED` (existing)
  - `isUnique == true` requires `this.isSearchable == true` → `UNIQUE_FIELD_MUST_BE_SEARCHABLE`
  - rely on constructor order: `setIsSearchable` runs before `setIsUnique`, so `this.isSearchable` is set
  - runs before `assignSearchKey`, so unique + non-searchable fails before any SK is chosen
- **🧩 Domain logic**
  - assign `this.isUnique = isUnique` after both checks

## 🏗️ Infrastructure Layer

### 📁 infrastructure/exceptionHandler

#### 📦 DefinedErrorCodes.ErrorCodes

- add enum constant `UNIQUE_FIELD_MUST_BE_SEARCHABLE` next to `IS_UNIQUE_FLAG_IS_REQUIRED`
- add enum constant `LIST_CUSTOM_FIELD_CAN_NOT_BE_UNIQUE` next to it
