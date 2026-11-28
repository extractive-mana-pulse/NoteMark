# NoteMark: progress

> **Checked on:** 28 Nov 2026, against the TRs in `Campus/App Challenges/NoteMark/` (Milestones 1–4 requirements,
> the "Offline-First Behavior" PDF for Milestone 4, and the API docs for Milestones 1 and 2).
> **Code state:** `main` at `241b625`, plus 26 uncommitted files (see [Uncommitted work](#uncommitted-work)).
> **Build:** `./gradlew :app:assembleDebug` passes. **Tests:** only the template tests exist.
>
> Legend: ✅ done · 🟡 partly done, or differs from the TR · ❌ not started

---

## Overview

| Milestone | Goal | ✅ | 🟡 | ❌ | Progress |
|---|---|:-:|:-:|:-:|---|
| **#1** Auth & onboarding | Splash, landing, login, register, session | 13 | 1 | 0 | `██████████` 96% |
| **#2** Notes | Note list, note detail, local + remote save | 12 | 8 | 2 | `███████░░░` 73% |
| **#3** Modes & Settings | View / Edit / Reader modes, Settings, logout | 14 | 4 | 2 | `████████░░` 80% |
| **#4** Offline-first & sync | Sync queue, WorkManager, conflicts, auto-save | 4 | 2 | 12 | `███░░░░░░░` 28% |
| **Total** | | **43** | **15** | **16** | **68%** |

The percentages count ✅ as 1 and 🟡 as ½.

---

## 👉 Continue from here

Milestones 1–3 work end to end but still have gaps against the TR. **Milestone 4 is the big remaining piece**: so far
it has only its UI (offline icon, sync-interval dropdown, "Sync Data" row) and a `SyncRecord` table that only
CREATE writes to.

Milestone 4 sits on top of the note data layer, and that layer has bugs that would break sync. Work in this order:

1. **Commit the current working tree** as a checkpoint. It builds, and it contains real fixes (ISO timestamps, the
   logout request body, the convention-plugin migration).
2. **[Step 1](#step-1--fix-the-data-layer-blocks-milestone-4): fix the data layer.** Start with the single
   database instance, the smallest and most important fix.
3. **[Step 3](#step-3--build-milestone-4): build Milestone 4** (sync worker → interval → Sync Data → logout flow →
   auto-save).
4. **[Step 2](#step-2--close-the-milestone-2--3-gaps): close the Milestone 2 and 3 UI gaps.** They're small and
   independent, so they can go in between the bigger tasks.

---

## Plan

### Step 1: Fix the data layer (blocks Milestone 4)

- [ ] **Use one Room database instance.** `provideNoteService` and `provideNoteServiceImpl` call
  `provideNoteDatabase()` directly ([AppModule.kt:76](app/src/main/java/com/example/notemark/core/di/AppModule.kt#L76),
  [:98](app/src/main/java/com/example/notemark/core/di/AppModule.kt#L98)), so each one builds its own database outside
  Hilt. A write through one instance doesn't invalidate the paging source of another, so the note list can go stale.
  Inject `NoteDatabase` as a parameter, and provide a single `NoteServiceImpl` that is bound to `NoteService`.
- [ ] **Write updates to Room first.** `updateNote` only calls the API
  ([NoteServiceImpl.kt:109](app/src/main/java/com/example/notemark/main/data/remote/repositoryImpl/NoteServiceImpl.kt#L109)),
  so an edit made offline is lost and the list keeps showing the old text.
- [ ] **Queue every change, and remove rows that succeeded.** Only CREATE writes a `SyncRecord`. UPDATE and DELETE
  need one too. A successful row is never removed, because `deleteSyncRecord` is passed the note ID instead of the
  record ID ([NoteServiceImpl.kt:87](app/src/main/java/com/example/notemark/main/data/remote/repositoryImpl/NoteServiceImpl.kt#L87)).
- [ ] **Run the API calls in an application-scoped `CoroutineScope`** (a tip from the Milestone 2 TR). They run in
  `viewModelScope` now, so leaving the screen cancels them. Provide a `@Singleton` `CoroutineScope(SupervisorJob() +
  Dispatchers.IO)` from Hilt.
- [ ] **Stop REFRESH from wiping local data.** `NoteRemoteMediator` runs `clearAll()` on every REFRESH
  ([NoteRemoteMediator.kt:48](app/src/main/java/com/example/notemark/main/data/remote/NoteRemoteMediator.kt#L48)),
  which deletes notes that haven't synced yet. In offline-first, Room is the source of truth.
- [ ] **Stop the APPEND refetch loop.** `getNotes()` ignores `page` and `size`. On your backend that returns *all*
  notes (`page` defaults to -1), and `endOfPaginationReached` is true only when the server has no notes at all
  ([NoteRemoteMediator.kt:55](app/src/main/java/com/example/notemark/main/data/remote/NoteRemoteMediator.kt#L55)).
  Each APPEND can therefore download everything again, which uses up the 400 requests/hour limit. Either send `page`
  and `size`, or fetch once with `page=-1` and return `endOfPaginationReached = true`.
- [ ] **Keep the session through network errors.** In `refreshTokens`, *any* exception or non-2xx response clears
  the tokens ([ClientFactory.kt:114-121](app/src/main/java/com/example/notemark/core/factory/ClientFactory.kt#L114)),
  so a timeout or a Render cold start during a background sync logs the user out. The API docs say to force logout
  only when `/api/auth/refresh` returns **401**.
- [ ] **Create exactly one note per FAB tap.** The FAB creates a note, then `CreateNoteScreen` creates a second one
  ([CreateNote.kt:141](app/src/main/java/com/example/notemark/main/presentation/screens/note/CreateNote.kt#L141)). The
  FAB also reuses one remembered UUID and timestamp for every tap
  ([Home.kt:187](app/src/main/java/com/example/notemark/main/presentation/screens/note/Home.kt#L187),
  [:190](app/src/main/java/com/example/notemark/main/presentation/screens/note/Home.kt#L190)). The TR wants one note
  titled **"New Note"**, opened by its ID on the Note Detail screen. `CreateNoteScreen` can then be deleted.

### Step 2: Close the Milestone 2 and 3 gaps

- [ ] **"Date created" shows the last-edited date.** Both metadata columns call `getFormattedUpdatedAt()`
  ([Details.kt:215](app/src/main/java/com/example/notemark/main/presentation/screens/note/Details.kt#L215),
  [:466](app/src/main/java/com/example/notemark/main/presentation/screens/note/Details.kt#L466)). Add a
  `getFormattedCreatedAtDetails()` that uses `formatAsDetailsDate()`.
- [ ] **Reader mode orientation.** Force landscape only on phones (smallest width < 600 dp). On exit, restore the
  saved original orientation instead of forcing portrait
  ([DetailsViewModel.kt:47](app/src/main/java/com/example/notemark/main/presentation/vm/DetailsViewModel.kt#L47)).
  The TR explicitly says not to fix it to portrait.
- [ ] **Reader mode back chevron** should pop the Note Detail screen. It only exits reader mode now
  ([Details.kt:291](app/src/main/java/com/example/notemark/main/presentation/screens/note/Details.kt#L291),
  [:401](app/src/main/java/com/example/notemark/main/presentation/screens/note/Details.kt#L401)).
- [ ] **Delete confirmation.** Replace the `ModalBottomSheet`
  ([Home.kt:507](app/src/main/java/com/example/notemark/main/presentation/screens/note/Home.kt#L507)) with a Material 3
  `AlertDialog`: title *"Delete Note?"*, body *"Are you sure you want to delete this note? This action cannot be
  undone."*, buttons **Delete** and **Cancel**.
- [ ] **Grid columns.** Tablet portrait should use 2 columns, not 3
  ([Home.kt:170](app/src/main/java/com/example/notemark/main/presentation/screens/note/Home.kt#L170)).
- [ ] **Note preview.** Remove `maxLines = 3` so each card grows to fit its content, up to 150 characters (phone) or
  250 (tablet). Phone landscape should use the phone limit too
  ([Home.kt:409](app/src/main/java/com/example/notemark/main/presentation/screens/note/Home.kt#L409),
  [:457](app/src/main/java/com/example/notemark/main/presentation/screens/note/Home.kt#L457)).
- [ ] **Logout** should open **Login**, not Landing
  ([Settings.kt:117](app/src/main/java/com/example/notemark/main/presentation/screens/Settings.kt#L117)).
- [ ] **"Save Note" in Edit mode** should return to View mode showing "Last edited: Just now". It navigates to the
  note list now ([EditNote.kt:119](app/src/main/java/com/example/notemark/main/presentation/screens/note/EditNote.kt#L119)).
  Milestone 4 removes this button, so it's enough to make leaving Edit mode return to View mode.
- [ ] **Edit screen polish:**
  - In landscape, show the top-bar content as a left sidebar.
  - Auto-focus the title field.
  - Use the placeholder *"Tap to enter note content"* (it's lorem-ipsum text now,
    [EditNote.kt:257](app/src/main/java/com/example/notemark/main/presentation/screens/note/EditNote.kt#L257)).
  - Make the content scrollable.
- [ ] **Keyboard overlap.** `android:windowSoftInputMode` is set on `<application>`
  ([AndroidManifest.xml:15](app/src/main/AndroidManifest.xml#L15)), where Android ignores it. Move it to
  `<activity>`, or use `Modifier.imePadding()`.
- [ ] **Forced logout.** When the refresh call returns 401, the tokens are cleared but the user stays on the current
  screen until the app restarts. Expose the session as a `StateFlow` and navigate to Login when it ends.

### Step 3: Build Milestone 4

Add the dependencies first: `androidx.work:work-runtime-ktx`, `androidx.hilt:hilt-work` (+ its KSP compiler), and
`androidx.datastore:datastore-preferences`.

- [ ] **`SyncWorker` (`@HiltWorker` `CoroutineWorker`).** Read the `SyncRecord` rows for the current user, oldest
  first, and replay each one: CREATE → `POST`, UPDATE → `PUT`, DELETE → `DELETE /{id}`. Remove each row once it
  succeeds, and return `Result.retry()` on a network failure. Your backend's rules
  (`backend/DECISIONS.md`) decide the edge cases:
  - `POST` of an ID that already exists → **409**. Treat it as success, since an earlier attempt got through.
  - `PUT` of an ID the server doesn't have → **404**. The note was deleted elsewhere, so drop the row.
  - `DELETE` is idempotent (**204** even if the note is already gone).
  - `PUT` applies last-write-wins on `lastEditedAt` on the server.
- [ ] **Sync interval.** Save the choice in DataStore (it's only held in `remember {}` now,
  [Settings.kt:102](app/src/main/java/com/example/notemark/main/presentation/screens/Settings.kt#L102)). Enqueue
  unique periodic work for 15 min, 30 min or 1 h with a `NetworkType.CONNECTED` constraint, and cancel it for
  "Manual only". Show "Manual only" in the TR's casing (the code shows "Manual Only").
- [ ] **Boot receiver.** WorkManager already restores its jobs after a reboot, but the TR asks for a
  `BOOT_COMPLETED` `BroadcastReceiver`. Add one (plus the `RECEIVE_BOOT_COMPLETED` permission) that re-enqueues the
  job from the saved interval.
- [ ] **Sync Data (two-way sync).** It shows the toast "This page is not available yet!" now
  ([Settings.kt:178](app/src/main/java/com/example/notemark/main/presentation/screens/Settings.kt#L178)).
  - Push the queue, then pull `GET /api/notes?page=-1`.
  - Merge by **last-write-wins** on `lastEditedAt`. Don't overwrite a local note that still has a pending queue row
    and is newer.
  - Delete local notes that the server no longer has, unless they have a pending CREATE.
  - Save the last successful sync time, and show it as *Never synced*, *Just now* (< 5 min), relative time
    (*"12 minutes ago"*, < 7 days), or `dd MMM yyyy, HH:mm`.
  - Show a centered `CircularProgressIndicator` while it runs.
- [ ] **Logout flow** (move it out of the composable, into a ViewModel or use case that runs in the app scope):
  - If offline, block logout with *"You need an internet connection to log out."*
  - If the queue has rows, show *"You have unsynced changes…"* with **Sync now** / **Log out without syncing**.
  - If the sync fails, show *"An error occurred during sync…"* with **Cancel** / **Log out without syncing**.
  - Log out without syncing: clear the notes and tokens, **keep** the queue rows.
  - Today `notesViewModel.clear()` runs in a `viewModelScope` that is being destroyed while the app navigates
    away ([Settings.kt:116](app/src/main/java/com/example/notemark/main/presentation/screens/Settings.kt#L116)), so
    the database clear can be cancelled.
- [ ] **Post-login recovery.** After login, enqueue a one-time sync if the queue has rows for this user.
- [ ] **Auto-save:**
  - Connect the Edit screen to `NotesViewModel.updateNoteTitle` / `updateNoteContent`. The 500 ms debounce is
    already written, but nothing calls it, and nothing calls `enterEditMode()` either, so it would return early.
  - Remove the "Save Note" button.
  - In `finishEditing`, set `lastEditedAt` with `DateFormatter.getCurrentIsoString()`. It writes epoch millis now
    ([NoteViewModel.kt:212](app/src/main/java/com/example/notemark/main/presentation/vm/NoteViewModel.kt#L212)),
    which the app shows as "Invalid date".

### Step 4: Housekeeping (optional)

- [ ] **Remove the debug logs that print tokens**
  ([Home.kt:117](app/src/main/java/com/example/notemark/main/presentation/screens/note/Home.kt#L117),
  [LoginScreen.kt:233](app/src/main/java/com/example/notemark/auth/presentation/login/screens/LoginScreen.kt#L233)).
- [ ] **Move the `X-User-Email` value** out of [HttpRoutes.kt](app/src/main/java/com/example/notemark/core/HttpRoutes.kt#L9)
  into `local.properties` → `BuildConfig`, so it isn't committed. `BASE_URL` is also defined twice: in `HttpRoutes`
  and as a `buildConfigField` that nothing reads.
- [ ] **Clear the Ktor bearer token cache** on login and logout
  (`client.authProvider<BearerAuthProvider>()?.clearToken()`). `loadTokens` runs only once, so after you log in again
  the client starts with the old tokens and only recovers through a 401 and a refresh.
- [ ] **Fix the login redirect.** In `HomeScreen`, `popUpTo(0) { inclusive }` sets nothing; it should be
  `inclusive = true` ([Home.kt:125](app/src/main/java/com/example/notemark/main/presentation/screens/note/Home.kt#L125)).
- [ ] **Delete dead code:**
  - `UserDataValidator`: unused, and its password rules contradict the TR. `FormValidation` is the one in use.
  - The empty `ProfileScreen`.
  - `SyncRecord` lives in `presentation/screens/note/`; move it next to `NoteEntity` in `data/local/`.
- [ ] **Finish the modularization.** The `:auth`, `:note`, `:core` and `:releases` sub-modules are empty scaffolds;
  all the code is still in `:app`.
- [ ] **Add tests**, starting with `SyncWorker` and the merge rules. Those are the easiest to get wrong.

---

## Requirement checklists

<details>
<summary><b>Milestone #1: Auth & onboarding</b> (13 ✅ · 1 🟡)</summary>

| | Requirement | Notes |
|:-:|---|---|
| ✅ | Splash: solid `#5977F7`, edge to edge | SplashScreen API, `Theme.NoteMark.Splash` |
| ✅ | Landing: title, subtitle, "Get Started" → Register, "Log In" → Login | |
| ✅ | Landing layouts: portrait (stacked), landscape (side by side), tablet (bottom-center sheet) | |
| ✅ | Login: email/password fields, placeholders, focus styles, eye toggle | |
| ✅ | Login: button enabled only with a valid email and a password; loading indicator | |
| ✅ | Login: snackbar *"Invalid login credentials"* on an API error | |
| ✅ | Login landscape: header on the left, only the inputs scroll | |
| ✅ | Registration: 4 fields, supporting text shown on focus | |
| ✅ | Registration: error state only when unfocused and not empty, with the TR's error texts | `FormValidation` |
| ✅ | Registration: "Create account" disabled until all rules pass; loading indicator | |
| ✅ | Back stack: Landing removed, one Login/Register instance, cleared after login | |
| ✅ | Session: tokens stored; `X-User-Email` and `Authorization: Bearer` headers | `SessionManager`, `HttpClientFactory` |
| ✅ | Automatic access-token refresh on 401 | Ktor `Auth` bearer plugin |
| 🟡 | Expired refresh token forces logout | Tokens are cleared, but the user isn't sent to Login until the app restarts |

</details>

<details>
<summary><b>Milestone #2: Notes</b> (12 ✅ · 8 🟡 · 2 ❌)</summary>

| | Requirement | Notes |
|:-:|---|---|
| ✅ | Login response `username` saved | Used for the initials avatar |
| ✅ | Notes API: create / update / get / delete | `NoteServiceImpl` |
| ✅ | Create: saved locally and remotely | Also writes a sync-queue row |
| ✅ | Delete: saved locally and remotely | No sync-queue row |
| 🟡 | Update: saved locally and remotely | **Remote only**: Room isn't updated |
| ❌ | API calls in an application-scoped `CoroutineScope` | Uses `viewModelScope` |
| ✅ | Top bar: app name, initials avatar (PH / PL / FL rules) | `getInitials()` |
| ✅ | Staggered grid; placeholder when there are no notes | `LazyVerticalStaggeredGrid` + Paging 3 |
| 🟡 | 2 columns in portrait and on tablets, 3 in landscape | Tablet portrait uses 3 |
| ✅ | Tap a note → Note Detail | |
| 🟡 | Long press → M3 dialog *"Delete Note?"* with Delete / Cancel | A bottom sheet instead, with no Cancel button |
| ✅ | Card: date (`19 Apr` / `19 Apr 2024`), title | |
| 🟡 | Preview limited to 150 (phone) / 250 (tablet) characters; card sized to its content | `maxLines = 3` cuts cards short; phone landscape uses 250 |
| ✅ | FAB with a gradient background | |
| 🟡 | FAB creates a note titled **"New Note"** and opens Note Detail with its ID | Title is "Note Title"; opens a separate Create screen; creates 2 notes per tap |
| ✅ | Edit: title and content pre-filled | `EditNoteScreen` |
| ✅ | "x" with a *"Discard Changes?"* dialog when there are changes | Not on the Create screen |
| ✅ | "Save Note" updates the note and leaves the screen | |
| ❌ | Landscape: top-bar content as a left sidebar | |
| 🟡 | Title field gains focus automatically | Create screen only |
| 🟡 | Placeholders *"Note Title"* / *"Tap to enter note content"* | Content placeholder is lorem-ipsum text |
| 🟡 | Content scrollable; the keyboard never covers the text | Edit screen doesn't scroll; `windowSoftInputMode` is on the wrong manifest element |

</details>

<details>
<summary><b>Milestone #3: Modes & Settings</b> (14 ✅ · 4 🟡 · 2 ❌)</summary>

| | Requirement | Notes |
|:-:|---|---|
| ✅ | Settings icon in the note list toolbar | |
| ✅ | Settings: title + back chevron | |
| ✅ | Log out item: red icon and text | |
| ✅ | Logout clears the database and tokens and calls `POST /api/auth/logout` | The request body was added in the uncommitted changes |
| 🟡 | Logout clears the back stack and opens **Login** | Opens Landing |
| ✅ | View mode by default; back chevron + "All Notes" | |
| ✅ | View mode landscape: header to the left of the content | |
| ✅ | Metadata row between two dividers | |
| ❌ | "Date created" shows the creation date | **Bug:** shows the last-edited date |
| ✅ | Dates as `dd MMM yyyy, HH:mm`, or *"Just now"* if under 5 min | `DateFormatter` |
| ✅ | Extended FAB with pencil (Edit) and book (Reader) | |
| ✅ | Reader: book icon highlighted; back chevron and FAB fade out | |
| ✅ | Reader: tap to show; auto-hide after 5 s, on scroll, or on tap | `DetailsViewModel` |
| 🟡 | Reader: landscape forced on phones only (sw < 600 dp) | Forced on every device |
| ❌ | Leaving Reader restores the previous orientation | Forces portrait |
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
| ❌ | Sync resumes after a reboot (Broadcast Receiver) | |
| ❌ | "Sync Data" runs a two-way sync | Shows a "not available yet" toast |
| ❌ | Last sync text: Never synced / Just now / relative / full date | Shows "Last sync:" with no value |
| ❌ | Loading indicator while syncing | |
| ❌ | Logout blocked when offline | |
| ❌ | Unsynced-changes dialog before logout; sync, then log out | |
| ✅ | Sync queue table with `userId`, `noteId`, `operation`, `payload`, `timestamp` | `SyncRecord` + `SyncDao` |
| ✅ | Internal user ID, not the username or email | Derived from the username with `UUID.nameUUIDFromBytes` |
| 🟡 | Every create / edit / delete is queued | CREATE only; rows are never removed |
| ❌ | WorkManager processes the queue, with retries | No WorkManager dependency yet |
| ❌ | Post-login sync recovery | |
| ❌ | Local database stays the source of truth | REFRESH wipes the local table |
| ❌ | Last-write-wins conflict resolution on `lastEditedAt` | The backend does LWW; the client doesn't |
| 🟡 | Debounced auto-save (500–1000 ms); "Save Note" button removed | Logic is in `NotesViewModel` but not connected; the button is still there |
| ❌ | `lastEditedAt` updated when returning to View mode | |

</details>

---

## Uncommitted work

The working tree has 26 modified files on top of `241b625`. It builds. In short:

| Area | Change |
|---|---|
| Backend | Base URL switched to your self-hosted API (`notemark-api-iy55.onrender.com`); 120 s Ktor timeouts for Render cold starts |
| Timestamps | Create, edit and auto-save send ISO-8601 (`DateFormatter.getCurrentIsoString()`) instead of epoch millis |
| Logout | `POST /api/auth/logout` now sends `{"refreshToken": …}`, and `LogoutService` returns `Boolean` |
| Build | `:app` and the module scaffolds use the `notemark.*` convention plugins; KSP and Room plugins in the catalog; module namespaces fixed |
| Versions | Kotlin `2.3.0` → `2.2.10`, Room `2.7.2` → `2.8.4` |
| Docs | `README.md` rewritten with a status section (it overlaps with this file) |
| Untracked | `app/schemas/` (Room schema exports, worth committing), `build-logic/.kotlin/` and `.idea/*` files (better ignored) |

---

## Useful references

- **TRs and API docs:** `~/Desktop/All/Campus/App Challenges/NoteMark/Milestone #1…#4/`
- **Figma:** <https://www.figma.com/design/3eLOJSbYh6HVwIYVcqR5YE/NoteMark>
- **Your backend's API rules** (409 / 404 / 204, LWW, `page=-1`): `~/Desktop/All/Campus/App Challenges/NoteMark/backend/DECISIONS.md`
- **Rate limit:** 400 requests/hour. **Debug header:** `Debug: true` makes access tokens expire after 30 s, to test
  the refresh logic.
