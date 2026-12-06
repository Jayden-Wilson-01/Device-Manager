# Readme
Developer: Jayden-James Wilson - 2608303

App Title: Device Manager

Github: https://github.com/Jayden-Wilson-01/Device-Manager

Demo Video (In case project doesn't work): https://youtu.be/JCEFaBHjuvg

## Design.md
[https://github.com/Jayden-Wilson-01/Device-Manager/main/Design.md](https://github.com/Jayden-Wilson-01/Device-Manager/blob/main/design.md)

## Securtiy-review.md
[https://github.com/Jayden-Wilson-01/Device-Manager/blob/main/Security%20Review.md](https://github.com/Jayden-Wilson-01/Device-Manager/blob/main/security-review.md)

## Tool-review.md
[https://github.com/Jayden-Wilson-01/Device-Manager/blob/main/Tool%20Review.md](https://github.com/Jayden-Wilson-01/Device-Manager/blob/main/tool-review.md)

## AI-Usage.md
[https://github.com/Jayden-Wilson-01/Device-Manager/blob/main/AI%20Usage.md](https://github.com/Jayden-Wilson-01/Device-Manager/blob/main/ai-usage.md)

# AI Usage
I acknowledge use of \[Google Gemini\] from \[[https://gemini.google.com](https://gemini.google.com/app?pli=1)\] to help me complete my assessment in the following ways:
*   Used to help structure report and what to include
*   Used to generate State Hoisting statement in a way i could understand which was added to the report
*   Used to help outline what to add for the MVVM Architecture & State Management section of the report
*   Used to provided feedback on the MVVM Architecture & State Management section of the report
*   Provide feedback on wireframes specifically for annotating the compose structure.
*   Used to provide an outline of what should be mentioned for the Navigation & Resilience section of the report
*   AI did generate some refined parts for the document, but some i never used, unless specified inside the report as being (AI Generated)
*   Used inside my code to generate snippets ,help with apps delete operations, other things that can be found in ai chat logs and database api file, Files and code that use AI have been marked in comments
# Links to Chats
UI/UX & View Layer: [https://share.gemini.google/dR1NqV5g0TNO](https://share.gemini.google/dR1NqV5g0TNO)
MVVM Architecture & State Management: [https://share.gemini.google/K5w7mUHnFvnk](https://share.gemini.google/K5w7mUHnFvnk)
Navigation and Resilience: [https://share.gemini.google/ot8hwyX6tRY2](https://share.gemini.google/ot8hwyX6tRY2)
# Logs From Inside Android Studio
## 1\. Implementing Delete Device Functionality
### User Prompt
> "Implement the delete function, the button is found on the view device page, it should delete a devoce from the database."
### Summary of Actions & Output
*   Added `onDeleteDevice: (Device) -> Unit` callback to `viewDeviceScreen`.
*   Connected the "Delete" button in `ViewDevice.kt` to call `onDeleteDevice(device)` and navigate back.
*   Added `deleteDevice(deviceToDelete)` method in `InventoryViewModel.kt` and wired it in `MainActivity.kt`.
* * *
## 2\. Database Sync Strategy Query
### User Prompt
> "when deleting, is the database goven an updated list of all devices or does the current device get deleted via ID?"
### Summary of Actions & Output
*   Explained that the initial implementation sent an updated full array to root `.json` because Firebase RTDB stored items in a zero-indexed JSON Array.
*   Provided the user with the choice to switch to direct ID-based deletion (`DELETE /{id}.json`).
* * *
## 3\. Switching to Direct Deletion via ID
### User Prompt
> "i want it so it deletd the current device via ID"
### Summary of Actions & Output
*   Added `@DELETE("{id}.json")` endpoint in `FirebaseApiService.kt`.
*   Updated `deleteDevice` in `InventoryViewModel.kt` to issue `deleteDeviceById(targetId)`.
* * *
## 4\. Fixing Un-Deleted Items & Key Mismatches
### User Prompt
> "the device isnt deleetd from the databsse yet and when i reload the device is still visible ... fun deleteDevice ... doesnt even run"
### Summary of Actions & Output
*   Identified that seeded Firebase data used array index keys (`"0"`, `"1"`) rather than custom string IDs (`"ID-001"`), causing `DELETE /ID-001.json` requests to target non-existent keys in Firebase.
*   Added Firebase key resolution logic to `deleteDevice()`: inspects Firebase's live structure (`getDevicesJson()`), finds the exact key (`"0"`, `"1"`, `"ID-001"`), deletes `/{key}.json`, and calls `fetchDevices()`.
* * *
## 5\. Removal of Room & Local Storage Dependencies
### User Prompt
> "i want to remove all the room stuff and local storage, i just want romote storage via my api and databsse"
### Summary of Actions & Output
*   Removed `androidx.room3.common` dependencies from `app/build.gradle.kts` and `libs.versions.toml`.
*   Removed `@PrimaryKey` annotations and imports from `Device.kt`.
*   Cleared local disk persistence from `LoadData.kt`.
*   Converted `InventoryViewModel` to a standard `ViewModel()` relying purely on `FirebaseApiService` for all data operations.
* * *
## 6\. Fixing "Expected JsonObject" Deserialization Error
### User Prompt
> "when reloading the app i get a error: expected JsonObject"
### Summary of Actions & Output
*   Pinpointed that deleting items from a Firebase array leaves `null` (`JsonNull`) at deleted indices.
*   Updated `fetchDevices()` and `deleteDevice()` in `InventoryViewModel.kt` to include an explicit `if (element is JsonObject)` type guard check before deserialization, safely skipping `JsonNull` elements.

# AI Usage
I acknowledge use of \[Google Gemini\] from \[[https://gemini.google.com](https://gemini.google.com/app?pli=1)\] to help me complete my assessment in the following ways:
*   Used to help structure report and what to include
*   Used to generate State Hoisting statement in a way i could understand which was added to the report
*   Used to help outline what to add for the MVVM Architecture & State Management section of the report
*   Used to provided feedback on the MVVM Architecture & State Management section of the report
*   Provide feedback on wireframes specifically for annotating the compose structure.
*   Used to provide an outline of what should be mentioned for the Navigation & Resilience section of the report
*   AI did generate some refined parts for the document, but some i never used, unless specified inside the report as being (AI Generated)
*   Used inside my code to generate snippets ,help with apps delete operations, other things that can be found in ai chat logs and database api file, Files and code that use AI have been marked in comments
# Links to Chats
UI/UX & View Layer: [https://share.gemini.google/dR1NqV5g0TNO](https://share.gemini.google/dR1NqV5g0TNO)
MVVM Architecture & State Management: [https://share.gemini.google/K5w7mUHnFvnk](https://share.gemini.google/K5w7mUHnFvnk)
Navigation and Resilience: [https://share.gemini.google/ot8hwyX6tRY2](https://share.gemini.google/ot8hwyX6tRY2)
# Logs From Inside Android Studio
## 1\. Implementing Delete Device Functionality
### User Prompt
> "Implement the delete function, the button is found on the view device page, it should delete a devoce from the database."
### Summary of Actions & Output
*   Added `onDeleteDevice: (Device) -> Unit` callback to `viewDeviceScreen`.
*   Connected the "Delete" button in `ViewDevice.kt` to call `onDeleteDevice(device)` and navigate back.
*   Added `deleteDevice(deviceToDelete)` method in `InventoryViewModel.kt` and wired it in `MainActivity.kt`.
* * *
## 2\. Database Sync Strategy Query
### User Prompt
> "when deleting, is the database goven an updated list of all devices or does the current device get deleted via ID?"
### Summary of Actions & Output
*   Explained that the initial implementation sent an updated full array to root `.json` because Firebase RTDB stored items in a zero-indexed JSON Array.
*   Provided the user with the choice to switch to direct ID-based deletion (`DELETE /{id}.json`).
* * *
## 3\. Switching to Direct Deletion via ID
### User Prompt
> "i want it so it deletd the current device via ID"
### Summary of Actions & Output
*   Added `@DELETE("{id}.json")` endpoint in `FirebaseApiService.kt`.
*   Updated `deleteDevice` in `InventoryViewModel.kt` to issue `deleteDeviceById(targetId)`.
* * *
## 4\. Fixing Un-Deleted Items & Key Mismatches
### User Prompt
> "the device isnt deleetd from the databsse yet and when i reload the device is still visible ... fun deleteDevice ... doesnt even run"
### Summary of Actions & Output
*   Identified that seeded Firebase data used array index keys (`"0"`, `"1"`) rather than custom string IDs (`"ID-001"`), causing `DELETE /ID-001.json` requests to target non-existent keys in Firebase.
*   Added Firebase key resolution logic to `deleteDevice()`: inspects Firebase's live structure (`getDevicesJson()`), finds the exact key (`"0"`, `"1"`, `"ID-001"`), deletes `/{key}.json`, and calls `fetchDevices()`.
* * *
## 5\. Removal of Room & Local Storage Dependencies
### User Prompt
> "i want to remove all the room stuff and local storage, i just want romote storage via my api and databsse"
### Summary of Actions & Output
*   Removed `androidx.room3.common` dependencies from `app/build.gradle.kts` and `libs.versions.toml`.
*   Removed `@PrimaryKey` annotations and imports from `Device.kt`.
*   Cleared local disk persistence from `LoadData.kt`.
*   Converted `InventoryViewModel` to a standard `ViewModel()` relying purely on `FirebaseApiService` for all data operations.
* * *
## 6\. Fixing "Expected JsonObject" Deserialization Error
### User Prompt
> "when reloading the app i get a error: expected JsonObject"
### Summary of Actions & Output
*   Pinpointed that deleting items from a Firebase array leaves `null` (`JsonNull`) at deleted indices.
*   Updated `fetchDevices()` and `deleteDevice()` in `InventoryViewModel.kt` to include an explicit `if (element is JsonObject)` type guard check before deserialization, safely skipping `JsonNull` elements.


# Chat Session Summary: Room Integration & Offline/Online Sync

## 1. Request: Add Room Database & Repository Pattern with Offline/Online Sync
- **User Prompt**: Add ROOM where devices can be stored locally and remotely. Use local storage when offline, and sync changes to both remote and local storage when connected so both always have the same data. Implement a repository since there are now 2 data sources.
- **Agent Summary**: 
  - Added Room dependencies (`room-runtime`, `room-ktx`, `room-compiler`) and KSP compiler configuration.
  - Annotated `Device` model with `@Entity` and `@PrimaryKey`.
  - Created `DeviceDao` and `AppDatabase` singleton.
  - Implemented `DeviceRepository` as the single source of truth managing Room local storage and Firebase remote API.
  - Updated `InventoryViewModel` to observe Room flows and handle offline/online states.

## 2. Request: Debug App Crash ("The app keeps stopping for some reason?")
- **User Prompt**: The app keeps stopping for some reason?
- **Agent Summary**:
  - Inspected `logcat` and identified a `ClassNotFoundException: MainActivity` caused by missing Kotlin Android plugin compilation configuration after build edits.
  - Restored `kotlin-android` plugin registration, uninstalled old cached packages, and cleanly re-installed the debug build.

## 3. Request: Automatic Network Syncing
- **User Prompt**: sync automatically when i regain internet connection
- **Agent Summary**:
  - Implemented `NetworkObserver` utilizing `ConnectivityManager.NetworkCallback` and `ACCESS_NETWORK_STATE` permission.
  - Integrated `NetworkObserver` into `InventoryViewModel` to automatically invoke `syncData()` whenever internet connectivity is regained.

## 4. Request: Fix Load Crash & Verify Operation
- **User Prompt**: the app stops working on load again
- **Agent Summary**:
  - Fixed KSP1 / KSP2 stability by adding `ksp.useKSP2=false` in `gradle.properties`.
  - Rebuilt and verified successful app startup and UI rendering via `ui_state` inspection on the emulator.

