<img style="width: 100%; height: auto;" alt="image" src="https://github.com/user-attachments/assets/047dafde-2f3d-4b6d-b791-341f68ab7389" />

# 📝 NoteMark

A note-taking Android app built with **Kotlin** and **Jetpack Compose** for the Mobile Dev Campus
*NoteMark* app challenge (4 milestones).

---

## 📍 Where the project stands

> Audited against the four milestone requirement documents and API docs on **28 Nov 2026**.
> Legend: ✅ done · 🟡 partly done or differs from the spec · ❌ not started

| Milestone | Goal | ✅ | 🟡 | ❌ | Status |
|---|---|:-:|:-:|:-:|---|
| **#1** Auth & onboarding | Splash, landing, login, registration, session | 13 | 1 | 0 | Nearly done |
| **#2** Notes | Note list, create/edit, local + remote save | 12 | 8 | 2 | Works, has spec gaps |
| **#3** Modes & Settings | View / Edit / Reader modes, Settings, logout | 14 | 4 | 2 | Works, has spec gaps |
| **#4** Offline-first & sync | Sync queue, WorkManager, conflicts, auto-save | 4 | 2 | 12 | **Mostly not started** |

### 👉 You are here

Milestones 1–3 work end to end, with some gaps against the spec. **Milestone 4 is the next big piece**: so far only
its UI shells (offline icon, sync-interval dropdown, "Sync Data" row) and an empty `SyncRecord` table exist.

Milestone 4 is built on top of the data layer, and that layer currently has bugs that would break sync.
Fix it first ([Step 1](#step-1--fix-the-data-layer-blocks-milestone-4)), then build the sync engine
([Step 3](#step-3--build-milestone-4)). The UI fixes in [Step 2](#step-2--close-the-milestone-2--3-gaps) are small
and can go in at any point.

---

## 🧭 Plan from here

### Step 1 — Fix the data layer (blocks Milestone 4)

- [ ] **Use a single Room database instance.** `AppModule` calls `provideNoteDatabase()` directly
  ([AppModule.kt:76](app/src/main/java/com/example/notemark/core/di/AppModule.kt#L76),
  [:98](app/src/main/java/com/example/notemark/core/di/AppModule.kt#L98)), which builds extra database
  instances outside Hilt. Writes made through one instance don't invalidate the paging source of another, so the note list
  doesn't refresh. Inject `NoteDatabase` instead, and provide one `NoteServiceImpl`.
- [ ] **Save updates to Room first.** `updateNote` only calls the API
  ([NoteServiceImpl.kt:109](app/src/main/java/com/example/notemark/note/data/remote/repositoryImpl/NoteServiceImpl.kt#L109)),
  so edits made offline are lost.
- [ ] **Queue every change.** Only CREATE writes a `SyncRecord`. Add one for UPDATE and DELETE as well. Successful records
  are never removed, because `deleteSyncRecord` is passed the note ID instead of the record ID
  ([NoteServiceImpl.kt:87](app/src/main/java/com/example/notemark/note/data/remote/repositoryImpl/NoteServiceImpl.kt#L87)).
- [ ] **Run API calls in an application-scoped `CoroutineScope`** (a Milestone 2 tip). They currently run in
  `viewModelScope` and get cancelled when the user leaves the screen.
- [ ] **Stop the refresh from wiping local data.** `NoteRemoteMediator` clears the notes table on every REFRESH
  ([NoteRemoteMediator.kt:48](app/src/main/java/com/example/notemark/note/data/remote/NoteRemoteMediator.kt#L48)),
  which deletes notes that haven't synced yet. In an offline-first app, the local database is the source of truth.
- [ ] **Create exactly one note per FAB tap.** The FAB on the note list creates a note, and then `CreateNoteScreen`
  creates a second one ([CreateNote.kt:141](app/src/main/java/com/example/notemark/note/presentation/screens/note/CreateNote.kt#L141)).
  The FAB also reuses one remembered UUID for every tap
  ([Home.kt:187](app/src/main/java/com/example/notemark/note/presentation/screens/note/Home.kt#L187)).
  The spec wants one note titled **"New Note"**, opened by its ID on the Note Detail screen.

### Step 2 — Close the Milestone 2 & 3 gaps

- [ ] **"Date created" shows the last-edited date.** Both metadata columns call `getFormattedUpdatedAt()`
  ([Details.kt:215](app/src/main/java/com/example/notemark/note/presentation/screens/note/Details.kt#L215)).
- [ ] **Reader mode orientation:** only force landscape on phones (smallest width < 600 dp). On exit, restore the saved
  orientation instead of forcing portrait
  ([DetailsViewModel.kt:47](app/src/main/java/com/example/notemark/note/presentation/vm/DetailsViewModel.kt#L47)).
  The spec explicitly says not to fix it to portrait.
- [ ] **Reader mode back chevron** should pop the Note Detail screen. Right now it only exits reader mode.
- [ ] **Delete confirmation:** replace the `ModalBottomSheet`
  ([Home.kt:507](app/src/main/java/com/example/notemark/note/presentation/screens/note/Home.kt#L507)) with a Material 3
  `AlertDialog`: title *"Delete Note?"*, buttons **Delete** / **Cancel**.
- [ ] **Grid columns:** tablet portrait should use 2 columns, not 3
  ([Home.kt:170](app/src/main/java/com/example/notemark/note/presentation/screens/note/Home.kt#L170)).
- [ ] **Note preview:** drop `maxLines = 3` so each card grows with its content, up to the 150-character (phone) or
  250-character (tablet) limit. Phone landscape should also use the phone limit
  ([Home.kt:409](app/src/main/java/com/example/notemark/note/presentation/screens/note/Home.kt#L409)).
- [ ] **Logout** should go to the **Login** screen, not Landing
  ([Settings.kt:117](app/src/main/java/com/example/notemark/note/presentation/screens/Settings.kt#L117)).
- [ ] **"Save Note" in edit mode** should return to View mode showing "Last edited: Just now". It currently navigates to
  the note list.
- [ ] **Edit screen polish:**
  - Show the top-bar content as a left sidebar in landscape.
  - Auto-focus the title field.
  - Use the placeholders *"Note Title"* and *"Tap to enter note content"*.
  - Make the content scrollable.
- [ ] **Keyboard overlap:** `android:windowSoftInputMode` is set on `<application>`
  ([AndroidManifest.xml:15](app/src/main/AndroidManifest.xml#L15)), where Android ignores it. Move it to the
  `<activity>`, or use `Modifier.imePadding()`.
- [ ] **Forced logout:** when the refresh call returns 401, the tokens are cleared, but the user stays on the current
  screen until the app restarts. Watch the session state and navigate to Login when it ends.

### Step 3 — Build Milestone 4

- [ ] **`SyncWorker` (`CoroutineWorker`):** read the `sync_queue` rows for the current user ID and send each one to the
  API: CREATE → `POST`, UPDATE → `PUT`, DELETE → `DELETE`. Remove a row once it succeeds; return `Result.retry()` on
  failure.
- [ ] **Sync interval:** save the choice (DataStore). Enqueue unique periodic work for 15 min, 30 min, or 1 h, and cancel
  it for "Manual only".
- [ ] **Boot receiver:** WorkManager already reschedules work after a reboot, but the spec asks for a `BOOT_COMPLETED`
  `BroadcastReceiver`. Add one that re-enqueues the job from the saved interval.
- [ ] **Sync Data (two-way sync):**
  - Push the queue, then pull `GET /api/notes?page=-1`.
  - Merge with **last-write-wins** on `lastEditedAt`.
  - Apply server-side deletions to the local notes.
  - Save the last successful sync time and show it as *Never synced* / *Just now* / *"12 minutes ago"* /
    `dd MMM yyyy, HH:mm` (older than 7 days).
  - Show a centred `CircularProgressIndicator` while syncing.
- [ ] **Logout flow:**
  - If offline, block logout with *"You need an internet connection to log out."*
  - If there are unsynced changes, show a dialog: **Sync now** / **Log out without syncing**.
  - If the sync fails, show the error dialog: **Cancel** / **Log out without syncing**.
  - When logging out without syncing, keep the sync queue rows.
- [ ] **Post-login recovery:** after login, run a one-time sync if the queue has rows for this user.
- [ ] **Auto-save:**
  - Connect the edit screen to `NotesViewModel.updateNoteTitle` / `updateNoteContent`. The 500 ms debounce is already
    written but nothing calls it.
  - Remove the "Save Note" / "Update Note" button.
  - In `finishEditing`, set `lastEditedAt` with `DateFormatter.getCurrentIsoString()`. It currently writes epoch millis
    ([NoteViewModel.kt:212](app/src/main/java/com/example/notemark/note/presentation/vm/NoteViewModel.kt#L212)), which
    would show as "Invalid date".

### Step 4 — Housekeeping (optional)

- [ ] **Remove debug logs that print tokens.** `HomeScreen` and `LoginScreen` write the access and refresh tokens to
  Logcat.
- [ ] **Move the `X-User-Email` value** out of `HttpRoutes.kt` into `local.properties` / `BuildConfig`, so it isn't
  committed.
- [ ] **Send pagination parameters.** `getNotes()` ignores its `page` / `size` arguments and never sends them to the API.
- [ ] **Fix the login redirect.** In `HomeScreen`, `popUpTo(0) { inclusive }` doesn't set anything; it should be
  `inclusive = true`
  ([Home.kt:125](app/src/main/java/com/example/notemark/note/presentation/screens/note/Home.kt#L125)).
- [ ] **Delete dead code:**
  - `UserDataValidator`: unused, and its password rules (9+ characters, uppercase) contradict the spec. `FormValidation`
    is the validator actually in use.
  - The empty `ProfileScreen`.
- [ ] **Finish the modularization.** The `:auth`, `:note`, `:core`, and `:releases` sub-modules are empty scaffolds, and
  all the code still lives in `:app`.
- [ ] **Add tests.** Only the template tests exist so far.

---

## ✅ Requirement checklists

<details>
<summary><b>Milestone #1: Auth & onboarding</b> (13 ✅ · 1 🟡)</summary>

| | Requirement | Notes |
|:-:|---|---|
| ✅ | Splash: solid `#5977F7`, edge to edge | SplashScreen API, `Theme.NoteMark.Splash` |
| ✅ | Landing: title, subtitle, "Get Started" → Register, "Log In" → Login | |
| ✅ | Landing layouts: portrait (stacked), landscape (side by side), tablet (bottom-centre sheet) | |
| ✅ | Login: email/password fields, placeholder, focus styles, eye toggle | |
| ✅ | Login: button enabled only with a valid email and a password, loading indicator | |
| ✅ | Login: snackbar *"Invalid login credentials"* on API error | |
| ✅ | Login landscape: header on the left, only the inputs scroll | |
| ✅ | Registration: 4 fields, supporting text shown on focus | |
| ✅ | Registration: error state only when the field is unfocused and not empty, with the spec's error texts | |
| ✅ | Registration: "Create account" disabled until all rules pass, loading indicator | |
| ✅ | Back stack: Landing removed, single Login/Register instance, cleared after login | |
| ✅ | Session: tokens stored, `X-User-Email` and `Authorization: Bearer` headers | `SessionManager`, `HttpClientFactory` |
| ✅ | Auto-refresh of the access token on 401 | Ktor `Auth` bearer plugin |
| 🟡 | Expired refresh token forces logout | Tokens are cleared, but the user isn't sent to Login until the app restarts |

</details>

<details>
<summary><b>Milestone #2: Notes</b> (12 ✅ · 8 🟡 · 2 ❌)</summary>

| | Requirement | Notes |
|:-:|---|---|
| ✅ | Login response `username` saved | Used for the initials avatar |
| ✅ | Notes API: create / update / get / delete | `NoteServiceImpl` |
| ✅ | Create: saved locally and remotely | Plus a sync-queue row |
| ✅ | Delete: saved locally and remotely | No sync-queue row |
| 🟡 | Update: saved locally and remotely | **Remote only**: Room isn't updated |
| ❌ | API calls in an application-scoped `CoroutineScope` | Uses `viewModelScope` |
| ✅ | Top bar: app name, initials avatar (PH / PL / FL rules) | `getInitials()` |
| ✅ | Staggered grid, placeholder when empty | `LazyVerticalStaggeredGrid` + Paging 3 |
| 🟡 | 2 columns portrait/tablet, 3 landscape | Tablet portrait uses 3 |
| ✅ | Tap a note → Note Detail | |
| 🟡 | Long press → M3 dialog *"Delete Note?"* with Delete / Cancel | Bottom sheet instead; no Cancel button |
| ✅ | Card: date (`19 Apr` / `19 Apr 2024`), title | |
| 🟡 | Preview limited to 150 (phone) / 250 (tablet) characters, card sized to its content | `maxLines = 3` cuts cards short; phone landscape uses 250 |
| ✅ | FAB with gradient background | |
| 🟡 | FAB creates a note titled **"New Note"** and opens Note Detail with its ID | Title is "Note Title"; opens a separate Create screen; creates 2 notes per tap |
| ✅ | Edit: title and content pre-filled | `EditNoteScreen` |
| ✅ | "x" with *"Discard Changes?"* dialog when there are changes | Not on the Create screen |
| ✅ | "Save Note" updates the note and leaves the screen | |
| ❌ | Landscape: top bar content as a left sidebar | |
| 🟡 | Title field auto-focuses | Create screen only |
| 🟡 | Placeholders *"Note Title"* / *"Tap to enter note content"* | Uses "Note title" and lorem-ipsum text |
| 🟡 | Content scrollable, keyboard never overlaps the text | Edit screen isn't scrollable; `windowSoftInputMode` is on the wrong manifest element |

</details>

<details>
<summary><b>Milestone #3: Modes & Settings</b> (14 ✅ · 4 🟡 · 2 ❌)</summary>

| | Requirement | Notes |
|:-:|---|---|
| ✅ | Settings icon in the note list toolbar | |
| ✅ | Settings: title + back chevron | |
| ✅ | Log out item: red icon and text | |
| ✅ | Logout clears the database and tokens, and calls `POST /api/auth/logout` | |
| 🟡 | Logout clears the back stack and opens **Login** | Opens Landing |
| ✅ | View mode by default; back chevron + "All Notes" | |
| ✅ | View mode landscape: header to the left of the content | |
| ✅ | Metadata row between two dividers | |
| ❌ | "Date created" shows the creation date | **Bug:** shows the last-edited date |
| ✅ | Dates as `dd MMM yyyy, HH:mm`, *"Just now"* if under 5 min | `DateFormatter` |
| ✅ | Extended FAB with pencil (Edit) and book (Reader) | |
| ✅ | Reader: book icon highlighted, back chevron and FAB fade out | |
| ✅ | Reader: tap to show, auto-hide after 5 s, on scroll, or on tap | `DetailsViewModel` |
| 🟡 | Reader: landscape forced on phones only (sw < 600 dp) | Forced on every device |
| ❌ | Reader exit restores the previous orientation | Forces portrait |
| 🟡 | Reader: back chevron pops the screen | Exits reader mode instead |
| ✅ | Edit mode: "x" icon, discard dialog | Built as a separate `EditNoteScreen` |
| ✅ | Discard, or no changes → back to View | |
| 🟡 | Save → back to View with "Last edited: Just now" | Goes to the note list |
| ✅ | Extended FAB hidden in Edit mode | |

</details>

<details open>
<summary><b>Milestone #4: Offline-first & sync</b> (4 ✅ · 2 🟡 · 12 ❌), <i>current milestone</i></summary>

| | Requirement | Notes |
|:-:|---|---|
| ✅ | Offline icon in the note list, shown only when offline | `AndroidConnectivityObserver` |
| ✅ | Settings "Sync interval" row with dropdown (Manual only / 15 min / 30 min / 1 hour) | UI only |
| ❌ | The chosen interval is saved and drives background sync | Kept in `remember {}`; nothing is scheduled |
| ❌ | Sync survives a reboot (Broadcast Receiver) | |
| ❌ | "Sync Data" runs a two-way sync | Shows the toast "This page is not available yet!" |
| ❌ | Last sync text: Never synced / Just now / relative / full date | Shows "Last sync:" with no value |
| ❌ | Loading indicator while syncing | |
| ❌ | Logout blocked when offline | |
| ❌ | Unsynced-changes dialog before logout; sync, then logout | |
| ✅ | Sync queue table with `userId`, `noteId`, `operation`, `payload`, `timestamp` | `SyncRecord` + `SyncDao` |
| ✅ | Internal user ID, not the username or email | Derived from the username with `UUID.nameUUIDFromBytes` |
| 🟡 | Every create / edit / delete is queued | CREATE only; rows are never removed |
| ❌ | WorkManager processes the queue, with retries | No WorkManager dependency yet |
| ❌ | Post-login sync recovery | |
| ❌ | Local database stays the source of truth | The REFRESH wipes the local table |
| ❌ | Last-write-wins conflict resolution on `lastEditedAt` | The backend does LWW; the client doesn't |
| 🟡 | Debounced auto-save (500–1000 ms); "Save Note" button removed | Logic is in `NotesViewModel` but not connected; the button is still there |
| ❌ | `lastEditedAt` updated when returning to View mode | |

</details>

---

## 🏗️ Architecture

The project is set up for a **multi-module, feature-based** layout, with each feature split into `data`, `domain`, and
`presentation`. Right now the feature modules are empty scaffolds, and **all code lives in `:app`**, organized by
package:

```
app/src/main/java/com/example/notemark/
├── auth/          # Landing, Login, Registration screens + login/register/logout services
├── main/          # Notes: Room (NoteEntity, SyncRecord), Ktor service, RemoteMediator, screens, view models
├── core/          # HttpClientFactory (Ktor + bearer refresh), SessionManager, Hilt modules, shared components
├── navigation/    # Auth and Home nav graphs, routes
└── ui/theme/      # Colors, typography

auth/ note/ core/ releases/   # {data, domain, presentation} module scaffolds, not used yet
build-logic/                  # Gradle convention plugins
```

## 🛠️ Tech stack

| Category | Technology |
|---|---|
| Language / UI | Kotlin, Jetpack Compose, Material 3, adaptive window size classes |
| DI | Dagger Hilt 2.56.2 |
| Networking | Ktor 3.2 (CIO engine, `Auth` bearer plugin with automatic token refresh) |
| Local storage | Room 2.7, SharedPreferences (session) |
| Lists | Paging 3 with `RemoteMediator` |
| Navigation | Navigation Compose (type-safe routes for Details / EditNote) |
| Other | SplashScreen API, Lottie, Kotlin Serialization, KSP |
| Still needed for Milestone 4 | WorkManager, DataStore |

## 🌐 API

The app talks to a **self-hosted copy** of the NoteMark API at `https://notemark-api-iy55.onrender.com`, set in
[`HttpRoutes.kt`](app/src/main/java/com/example/notemark/core/HttpRoutes.kt). The backend is a separate Spring Boot
project. The official challenge API is `https://notemark.pl-coding.com`.

| Endpoint | Used by |
|---|---|
| `POST /api/auth/register` | Registration |
| `POST /api/auth/login` → `accessToken`, `refreshToken`, `username` | Login |
| `POST /api/auth/refresh` | Ktor `refreshTokens {}` on 401 |
| `POST /api/auth/logout` | Settings → Log out |
| `GET/POST/PUT /api/notes`, `DELETE /api/notes/{id}` | Notes |

Every request carries the `X-User-Email` header. The limit is 400 requests per hour. To test token refresh, add the
header `Debug: true`, which makes access tokens expire after 30 s.

---

## 🚀 Getting started

### Prerequisites

- Android Studio Hedgehog or newer
- JDK 17+
- Android SDK

### Clone and build

```bash
git clone https://github.com/extractive-mana-pulse/NoteMark.git
cd NoteMark
./gradlew :app:assembleDebug
```

Or open the project in Android Studio and run the `:app` module on an emulator or device.

### Build configuration

Shared build configuration lives in the **convention plugins** under `build-logic`, which keeps each module's
`build.gradle.kts` small. Type-safe project accessors are enabled with
`enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")`.

---

## 🗺️ Other planned work

These come from the issue tracker and sit outside the challenge milestones:

- [ ] **Theme support:** light / dark / system theme switching
- [ ] **GitHub Releases integration:** in-app changelog (`:releases` module)
- [ ] **Feature-based modularization:** move the code from `:app` into the feature modules (in progress)
- [ ] **Status bar fix:** proper edge-to-edge status bar handling
- [ ] **Code rework:** general refactoring and quality improvements

---

## 🤝 Contributing

Contributions are welcome. Open an issue or submit a pull request:

1. Fork the repository
2. Create your feature branch: `git checkout -b feature/your-feature`
3. Commit your changes: `git commit -m 'Add your feature'`
4. Push to the branch: `git push origin feature/your-feature`
5. Open a Pull Request

## 📄 License

This project is open source. See the repository for license details.

## 👤 Author

**extractive-mana-pulse**: [GitHub Profile](https://github.com/extractive-mana-pulse)
