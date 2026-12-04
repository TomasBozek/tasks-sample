# Tasks

**English** · [Česky](README.cs.md)

An offline-first task manager for Android, written as a code sample: Kotlin,
Jetpack Compose, Navigation 3, Room and WorkManager.

<p>
  <img src="docs/screenshots/task-list.png" width="190" alt="Task list">
  <img src="docs/screenshots/task-detail.png" width="190" alt="Task detail">
  <img src="docs/screenshots/task-edit.png" width="190" alt="Task edit">
  <img src="docs/screenshots/task-list-dark.png" width="190" alt="Task list in the dark theme">
</p>

It is a small app with the structure of a large one. Every feature is a public
`api` module and a private `impl` module, and generic code lives in `:core`.
That is more modules than an app this size needs; the code inside each module
is kept as plain as possible.

There is no real server. One OkHttp interceptor plays its part, so every
request still goes through Retrofit, serialization, the auth interceptor and
error mapping.

## Run it

Open the project in Android Studio and run `app`, or:

```bash
./gradlew installDebug
```

Sign in with the demo account shown on the sign-in screen:
`demo@tasks.example`, password `tasks1234`.

**Settings → Developer tools** sets the simulated server's latency (0 ms,
500 ms, 2 s) and failure (no connection, server error, expired session). It is
the quickest way to see the loading, offline and error states, and what
happens when the session ends.

## What it does

- Tasks with search, filter and sort; categories; create, edit and delete.
- Works offline. A change is saved to Room first and uploaded in the
  background by WorkManager. A conflict is decided by the server's version of
  the task.
- Onboarding and sign in. The session token is encrypted with a key from the
  Android Keystore.
- Three tabs, each with its own back stack; a bottom bar on phones and a
  navigation rail on wide windows.
- Light and dark theme, English and Czech, edge to edge, predictive back.

## Where to look first

| Topic | File |
|---|---|
| Sync: upload, conflicts, fetch | [`TaskRepositoryImpl`](feature/tasks/impl/src/main/kotlin/com/sample/tasks/feature/tasks/data/TaskRepositoryImpl.kt) |
| Room queries and sync transactions | [`TaskDao`](feature/tasks/impl/src/main/kotlin/com/sample/tasks/feature/tasks/data/local/TaskDao.kt) |
| Background sync | [`SyncTasksWorker`](feature/tasks/impl/src/main/kotlin/com/sample/tasks/feature/tasks/data/sync/SyncTasksWorker.kt) |
| The presentation pattern | [`MviViewModel`](core/presentation/src/main/kotlin/com/sample/tasks/core/presentation/mvi/MviViewModel.kt), [`TaskListViewModel`](feature/tasks/impl/src/main/kotlin/com/sample/tasks/feature/tasks/presentation/tasklist/TaskListViewModel.kt) |
| Tabs and back stacks | [`Navigator`](core/presentation/src/main/kotlin/com/sample/tasks/core/presentation/navigation/Navigator.kt), [`TasksApp`](app/src/main/kotlin/com/sample/tasks/TasksApp.kt) |
| Session token encryption | [`AndroidKeystoreTokenCipher`](feature/auth/impl/src/main/kotlin/com/sample/tasks/feature/auth/data/local/AndroidKeystoreTokenCipher.kt) |
| HTTP errors to domain errors | [`safeApiCall`](core/network/src/main/kotlin/com/sample/tasks/core/network/SafeApiCall.kt), [`AuthInterceptor`](core/network/src/main/kotlin/com/sample/tasks/core/network/AuthInterceptor.kt) |
| The simulated server | [`FakeBackendInterceptor`](fakebackend/src/main/kotlin/com/sample/tasks/fakebackend/FakeBackendInterceptor.kt) |

## Architecture

### Modules

```mermaid
graph TD
    app[":app"] --> impl["feature impl"]
    app --> api
    app --> core
    app --> service
    app --> fakebackend
    impl --> api["feature api"]
    impl --> core[":core:*"]
    impl -. other features .-> api
    api --> domain[":core:domain"]
    core --> domain
    service[":service"] --> domain
    fakebackend[":fakebackend"] --> devtoolsApi[":feature:devtools:api"]
```

| Module | Contains |
|---|---|
| `:app` | composition root: `Application`, `MainActivity`, tabs, Koin start |
| `:core:domain` | pure Kotlin: `DataResult`, `DomainException`, interfaces any module may need |
| `:core:presentation` | `MviViewModel`, `Navigator`, theme, `App*` components |
| `:core:network` | OkHttp, Retrofit, `safeApiCall`, `AuthInterceptor` |
| `:core:system` | Android system services behind interfaces |
| `:core:testing` | test helpers shared by the modules' unit tests |
| `:service` | analytics and crash reporting behind interfaces |
| `:feature:auth`, `tasks`, `settings`, `devtools` | one `api` and one `impl` module each |
| `:feature:example` | the template for new features and screens, not part of the app |
| `:fakebackend` | the simulated server |
| `build-logic` | convention plugins |

- Only `:app` depends on an `impl` module. A feature that needs another
  feature uses its `api`: a navigation key or a small interface such as
  `SessionRepository`.
- Where a feature takes part in something another feature owns, the owner
  declares an interface and the others register implementations in Koin. Sign
  out calls every `SignOutCleanup`; `:app` collects every feature's screens
  through `EntryProviderInstaller`.
- Inside an `impl` module the packages are `presentation`, `domain`, `data`
  and `di`. `:core:domain` is a pure Kotlin module, so the build keeps Android
  out of it.

### Presentation

One-way data flow with three types per screen: **State** (an immutable data
class describing everything on screen), **Intent** (what the user did) and
**Effect** (a one-time instruction to the UI, such as navigate or show a
snackbar).

- The screen composable takes only `(state, onIntent)`, so it is previewed and
  tested without a ViewModel.
- Loading, data, empty, no results and error are one sealed `content` field,
  so two of them can never be true at once.
- Data from repositories enters State through
  `combine(...).stateIn(WhileSubscribed(5_000))`, never by collecting in
  `init`.
- Navigation uses Navigation 3. One `Navigator` owns the root stack and one
  stack per tab. Which flow is shown (onboarding, sign in or the tabs) follows
  stored state, so signing out or a 401 ends on the sign-in screen from
  anywhere.

Google's guidance recommends modelling one-time events as State too. This
project keeps Effects, because they give every user action one path through
the ViewModel, with two rules that make them safe: Effects go through a
buffered `Channel`, so one sent while the screen is not visible waits for it;
and an outcome that must not be lost (signed in, saved, session ended) is
State.

### Data and sync

The repository is the single source of truth and the UI only observes it.

| Rule | Why |
|---|---|
| A local change is saved to Room as pending and a sync is scheduled | the UI is instant and works offline |
| Ids are created on the device; every write is a `PUT` or `DELETE` to that id | repeating a request after a lost response changes nothing |
| Every write carries the server version it was based on; on a 409 the server's copy wins and the task detail says so | device clocks never decide who is newer |
| The server accepts an older version from the session that wrote the current one | a lost response is not a conflict, even when the task was edited again before the retry |
| A task becomes synced only if it was not edited during its upload | an edit made during the upload is not lost |
| Fetched data replaces only synced rows; pending and failed ones stay | unsent work survives a refresh |
| No connection or a server error is retried by WorkManager; an expired session ends the session; a rejected task is marked failed and the rest continue | one bad task does not block the queue |
| One sync runs at a time and repeats until nothing is pending | a change saved during a sync is not lost |

Errors cross the layers one way: a remote data source turns library and HTTP
errors into a `DomainException` (`safeApiCall`), the repository turns that into
a `DataResult` (`resultOf`), and the ViewModel handles it with `when`.

Tasks and categories are in Room, settings in a typed DataStore, the session
in a Preferences DataStore file that is excluded from backup.

## New feature or screen

`feature/example` is a minimal working feature that is compiled and tested
with the rest, so it cannot go out of date. Two short shell scripts copy and
rename it, so every feature and screen starts with the same shape:

```bash
./create_feature.sh notes
```

```bash
./create_screen.sh tasks TaskHistory
```

The first creates `feature/notes` with its `api` and `impl` modules and adds
them to `settings.gradle.kts`. The second adds a screen to an existing
feature: key, State, Intent, Effect, ViewModel, Screen and Entry, a model with
its repository and data source, strings in both languages and a ViewModel
test. Both print what is left to wire by hand.

## Tests and CI

```bash
./gradlew ktlintCheck lintDebug test
```

All tests run on the JVM, so CI runs every one of them:

- ViewModels (app start, task list, task edit, sign in) with hand-written fakes.
- The sync against an in-memory Room database: a failed sync keeps cached
  data, an edit during upload is uploaded again, a conflict replaces the
  local task, a task deleted on the server disappears.
- DAO, worker and a Compose UI test of the task list on Robolectric.
- Session storage with a fake cipher: the token is stored encrypted, and a
  token that cannot be decrypted reads as signed out.
- Sign out and remote config repositories, Navigator, use cases, mappers,
  network error mapping, the simulated server.
- One test that calls `verify()` on the whole Koin graph. Koin was chosen
  because it needs no code generation and its modules read like plain Kotlin;
  with this test a constructor parameter that has no definition fails in CI
  and not at run time.

GitHub Actions runs ktlint, Android lint with warnings as errors, the tests,
and the debug and release builds on every pull request and every push to
`main`. The release build runs R8 with resource shrinking; it is not signed.

An end-to-end [Maestro](https://maestro.dev) flow signs in, adds a task and
waits until it is synced: `maestro test maestro/add_task.yaml`.

## Tech stack

Kotlin, coroutines and Flow · Jetpack Compose, Material 3, Navigation 3 ·
Room, DataStore, WorkManager · Retrofit, OkHttp, kotlinx.serialization ·
Koin, Timber · JUnit, Turbine, Robolectric, Maestro · Gradle convention
plugins and a version catalog.

Minimum SDK 26, target SDK 37.

The [Inter](https://rsms.me/inter/) font is bundled under the
[SIL Open Font License](docs/licenses/Inter-OFL.txt).
