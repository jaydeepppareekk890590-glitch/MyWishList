# My Wishlist

A small, offline Android app for keeping wishes, goals, and things you want to remember. Give each wish a title, optionally add notes, and return to it whenever you need. Wishes are saved locally with Room.

## Purpose

This project explores a complete Android create/read/update/delete flow using Kotlin, Jetpack Compose, navigation, ViewModel state, coroutines, and a Room database. The refined version keeps the original idea and database format while improving editing, validation, error handling, and presentation.

## Features

- Add a wish with a required title and optional notes.
- View wishes newest first.
- Tap a wish to edit its title and full notes.
- Search across titles and notes without case sensitivity.
- Confirm before deleting a wish.
- Confirm before discarding an edited draft.
- Restore the editor draft during supported activity state recreation.
- Keep saved wishes when closing and reopening the app.
- Use matching light and dark themes.

There are no accounts, network calls, API keys, ads, or analytics. The interface avoids help buttons, promotional text, and toast popups.

## Screenshots

These are real captures of this project's UI on an Android emulator, with invented example wishes. They are stored in this repository and embedded below. The save-error example is exercised through a controlled test failure.

### Wishlist

<img src="docs/screenshots/wishlist.png" width="280" alt="Wishlist in My Wishlist">

### Empty list

<img src="docs/screenshots/empty.png" width="280" alt="Empty list in My Wishlist">

### Add a wish

<img src="docs/screenshots/add-wish.png" width="280" alt="Add a wish in My Wishlist">

### Edit a wish

<img src="docs/screenshots/edit-wish.png" width="280" alt="Edit a wish in My Wishlist">

### Validation

<img src="docs/screenshots/validation.png" width="280" alt="Validation in My Wishlist">

### Search

<img src="docs/screenshots/search.png" width="280" alt="Search in My Wishlist">

### No matching wishes

<img src="docs/screenshots/no-results.png" width="280" alt="No matching wishes in My Wishlist">

### Delete confirmation

<img src="docs/screenshots/delete-confirmation.png" width="280" alt="Delete confirmation in My Wishlist">

### Discard confirmation

<img src="docs/screenshots/discard-confirmation.png" width="280" alt="Discard confirmation in My Wishlist">

### Dark mode

<img src="docs/screenshots/dark-mode.png" width="280" alt="Dark mode in My Wishlist">

### Save failure

<img src="docs/screenshots/save-error.png" width="280" alt="Save failure in My Wishlist">

## Using the app

1. Tap **Add wish**.
2. Enter a title. Add notes if you want more detail.
3. Tap **Save wish**. The app returns to the list after the database confirms the save.
4. Tap a card to edit it. Your existing text is loaded before editing is enabled.
5. Use **Search wishes** to search the title or notes. Clear the search to see the complete list.
6. Tap the delete icon and confirm removal. Cancel keeps the wish.
7. Use Back to leave an editor. If the draft changed, choose **Keep editing** or **Discard**.

Titles are normalized by trimming the ends and collapsing repeated whitespace. A title must contain 1–80 characters after normalization. Notes are optional and limited to 2,000 characters after trimming. Saved wishes are shown newest first. Search changes what is displayed, not what is stored.

Database errors are shown in the interface. A failed save keeps the editor and its draft available so you can retry. A read error offers Retry; it does not reset the database. If an edited wish no longer exists, the editor shows an explicit unavailable message.

## Changes from the original

- Replaced mixed Material 2/3 widgets with a consistent Material 3 interface.
- Added a lavender light theme and matching dark colours, readable cards, an empty state, and search.
- Normalized the add-screen route to use the new-item ID `0`.
- Fixed edit prefilling: fields now wait for the actual database record instead of initializing from an empty placeholder.
- Kept drafts inside the editor instead of sharing title/description state between different wishes.
- Restored draft fields through saveable state and prevented loading from overwriting a restored draft.
- Waited for successful database writes before leaving the editor.
- Blocked duplicate save actions while a write is pending.
- Kept edits on failure and displayed generic error messages without logging wish contents.
- Replaced immediate swipe deletion with a delete icon and explicit confirmation.
- Added unsaved-change confirmation.
- Allowed wishes with only a title; notes are optional.
- Added input limits and normalized text at the repository boundary.
- Used Room's conflict-abort behavior instead of replacing records on ID conflicts.
- Checked update/delete row counts so a missing record is not reported as a successful change.
- Removed destructive-migration fallback. An unsupported future schema fails instead of silently erasing wishes.
- Kept the existing database name, version-one table, columns, and IDs.
- Replaced alpha/duplicated Compose dependencies with a consistent stable BOM and removed the unused Material 2 dependency.
- Removed ordinary comments from source/configuration while preserving Gradle wrapper licence notices and its interpreter directive.

## Components and data flow

**User action → validation → ViewModel → repository → Room → observable list state → UI**

| File | Responsibility |
| --- | --- |
| `MainActivity.kt` | Starts Compose and the app theme. |
| `Navigation.kt` / `Screen.kt` | Routes between the list and an editor identified by a wish ID. |
| `HomeView.kt` | List, search, empty/error states, and deletion confirmation. |
| `AddEditDetailView.kt` | Loads a wish, holds its draft, validates fields, and confirms discard. |
| `AppBar.kt` | Editor title and back action. |
| `WishViewModel.kt` | Observes wishes and coordinates loading, save state, errors, and successful editor navigation. |
| `WishRules.kt` | Shared title normalization and input limits. |
| `Data/Wish.kt` | The original Room entity and generated numeric ID. |
| `Data/WishDao.kt` | Parameterized database queries and affected-row counts. |
| `Data/WishRepository.kt` | Validates/normalizes writes and checks operation results. |
| `Data/WishDataBase.kt` | Room database definition, still version 1. |
| `Graph.kt` / `WishListApp.kt` | Small application-level database setup. |
| `ui/theme/` | Light/dark colours and typography. |

Storage work uses Room's coroutine support and IO dispatching. No new database or dependency-injection framework was added. The existing Kotlin/Compose/Room architecture remains in place.

## Build and run

Requirements:

- Android Studio, or the Android command-line SDK tools.
- **JDK 17** as the Gradle JDK.
- Android SDK Platform **34**, Build Tools, and Platform Tools.
- An emulator or device running **Android 7.0 / API 24 or later**.

Open this project in Android Studio, select JDK 17 for Gradle, sync, choose an emulator, and run `app`. A physical phone is not required.

The local SDK path belongs in the ignored `local.properties` file.

```sh
./gradlew assembleDebug
./gradlew testDebugUnitTest lintDebug
```

The APK is created at `app/build/outputs/apk/debug/app-debug.apk`.

```sh
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Toolchain: Gradle 8.2, Android Gradle Plugin 8.2.2, Kotlin 1.9.0, Compose compiler 1.5.1, Compose BOM 2023.10.01, Room 2.6.1, compile/target SDK 34, minimum SDK 24. This setup is for local development; store publication needs a separate review of current requirements and release signing.

## Data and privacy

Saved wishes use the original app-private `wishlist.db` database and `wish_table` schema. Existing version-one records remain compatible. Installing an update with the same application ID and signing certificate can retain the database; uninstalling or clearing app storage deletes it.

Backups and device transfer are disabled. There is no cloud sync or export feature. App-private storage is not an encrypted vault, so do not use wish notes to store credentials or other sensitive secrets.

No Internet or location permission is requested. No API configuration or external service account is needed.

Ignore rules exclude local SDK settings, environment files, credentials, signing keys, IDE state, build output, logs, and archives. Review the exact staged files before publishing. Browser uploads do not apply `.gitignore`, and ignore rules do not remove secrets from existing Git history.

## Verification

Debug assembly, **4 JVM unit tests**, **4 emulator tests**, and Android lint completed successfully. Lint warnings remain; they are not a guarantee of complete defect or vulnerability coverage.

Checks cover title normalization and bounds, optional notes, database CRUD, stable IDs, missing-record updates, and reading/reopening the original version-one database format.

The UI checks cover adding and editing wishes, blank-title validation, optional notes, preserving drafts during state restoration, search, deletion confirmation/cancellation, unsaved-change confirmation, light/dark UI, and keeping a draft when a write fails.

Run emulator checks with a separate test app ID so they do not replace your normal installed wishlist:

```sh
./gradlew connectedDebugAndroidTest -PisolatedTests -Pandroid.testInstrumentationRunnerArguments.class=com.example.mywishlist.WishFlowTest,com.example.mywishlist.WishRepositoryTest
```

The `isolatedTests` property builds the target as `com.example.mywishlist.verification`. Normal builds use `com.example.mywishlist`. UI tests inject a dedicated in-memory database; the compatibility test uses a uniquely named temporary database and removes it afterward. Existing personal wishes are not used as screenshot data.

Refresh screenshots with an emulator running:

```sh
python3 scripts/capture_screenshots.py
```

The Python file is only a development screenshot helper. It is not part of the Kotlin Android app runtime.

After running isolated checks, run `./gradlew assembleDebug` without `-PisolatedTests` to generate the normal APK.

## Limits

There is no purchase tracking, reminder system, budgeting, cloud sync, or account feature. Draft restoration relies on Android/Compose saved-state behavior and is not a promise to recover unsaved text after uninstall, force-stop, or storage clearing.

The emulator checks do not cover every Android version, locale, large-font setting, hardware keyboard, storage failure, or process interruption. Test success does not guarantee every bug or dependency vulnerability is eliminated. Dependency upgrades and production-release requirements should be reviewed separately.
