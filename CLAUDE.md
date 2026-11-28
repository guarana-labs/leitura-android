# Leitura (Android)

Android version of Leitura, the book-reading app whose web version lives in
`C:\Users\gabri\Documents\Dev\leitura` (React + Supabase). Same product, but this app is
**fully offline**: no accounts, no backend, no Supabase. The user imports EPUB files (PDF later),
the app extracts the text on the device and stores everything locally.

When a feature already exists on the web, read how it works there first, then make it feel like
an Android app rather than copying the site: Material 3 components, bottom sheets instead of
dropdowns and dialogs where it fits, swipe gestures, FABs, collapsing top bars, edge-to-edge,
immersive reading, haptics, predictive back.

The interface is in Brazilian Portuguese. Code, comments and commits are in English.

## Stack

Kotlin, Jetpack Compose (Material 3), type-safe Navigation Compose, Koin for DI,
kotlinx.serialization, Room (with KSP) for the library, Jsoup for reading EPUBs. Versions live in
`gradle/libs.versions.toml`, grouped into bundles (`libs.bundles.compose`, `libs.bundles.koin`,
`libs.bundles.room`). Add new libraries there, never inline in `app/build.gradle.kts`. Add a library
only when a feature needs it.

AGP 9 has Kotlin built in, so there is no `kotlin-android` plugin. The project compiles with Kotlin
2.2: check that a new library doesn't pull a newer `kotlin-stdlib` (Coil 3.6 needs 2.4, for example).

Room schemas are exported to `app/schemas` and committed. Changing an entity means bumping the
database version and adding a migration.

## Architecture

MVVM with MVI-style actions and events, organized by feature with clean layers:

```
br.guaranalabs.leitura_android/
├── LeituraApp.kt            Application, starts Koin with every feature module
├── MainActivity.kt          Only sets the theme and NavigationRoot
├── core/                    Shared by all features
│   ├── data/local/          Room database (books, pages, page_images), DAO, BookFileStorage (cover and image files)
│   ├── data/repository/     RoomBookRepository
│   ├── data/mock/           MockBooks: sample library for previews only (the app starts empty)
│   ├── di/                  coreModule (database, repositories)
│   ├── domain/              Book, BookPage, BookLanguage, BookRepository, Result, Error
│   ├── navigation/          Route (sealed, @Serializable) and NavigationRoot (NavHost)
│   └── presentation/        components/ (BookCover, BookProgress...) and util/ (ObserveAsEvents, format)
├── <feature>/               library (library, book_detail, edit_book), import_book, reader
│                            (import_book/data/epub: the EPUB parser, plain Kotlin + Jsoup, unit-tested;
│                             explained step by step in docs/epub-extraction.md — keep it in sync;
│                             how the reader colours and taps words: docs/word-rendering.md)
│   ├── data/                Repository implementations, DTOs, Room entities/DAOs, mappers
│   ├── domain/              Models and repository interfaces (no Android/framework code)
│   ├── di/                  <feature>Module (Koin)
│   └── presentation/<screen>/
│       ├── <Screen>State.kt     data class with defaults; derived values as getters
│       ├── <Screen>Action.kt    sealed interface, user intents: OnXClicked, OnXChanged
│       ├── <Screen>Event.kt     sealed interface, one-off effects: Navigate2X, ShowError
│       ├── <Screen>ViewModel.kt
│       ├── <Screen>Screen.kt    <Screen>ScreenRoot + stateless <Screen>Screen + preview
│       └── components/          Composables used only by this screen
└── ui/theme/
```

Rules:

- **ViewModel**: `private val _state = MutableStateFlow(XState())` / `val state = _state.asStateFlow()`.
  Update with `_state.update { it.copy(...) }`. Events go through
  `Channel<XEvent>()` exposed as `events = _events.receiveAsFlow()`. A single
  `fun onAction(action: XAction)` with an exhaustive `when`.
- **Screen**: `XScreenRoot` gets the ViewModel with `koinViewModel()`, collects state with
  `collectAsStateWithLifecycle()`, handles events with `ObserveAsEvents` and receives navigation
  as lambdas. `XScreen(state, onAction, modifier)` is stateless and has a `@PreviewLightDark` preview.
  `NavigationRoot` only wires routes to `ScreenRoot`s; it never creates ViewModels itself.
- **Repositories**: interface in `domain`, `XRepositoryImpl` in `data`, bound in Koin with
  `singleOf(::XRepositoryImpl).bind<XRepository>()`. Fallible calls return
  `Result<T, SomeError>` and are consumed with `.onSuccess { }` / `.onError { }`.
  Streams from the database are `Flow`.
- **Mappers** are extension functions: `XEntity.toX()`, `X.toXEntity()`.
- **Strings** go in `res/values/strings.xml`, never hardcoded in composables. Counts use `<plurals>`.
- **Previews**: every screen and component has `@PreviewLightDark` previews fed by `MockBooks`, so the
  whole UI can be checked in Android Studio without running the app.
- **Icons** are Material vector drawables in `res/drawable` (no icons library).
- **Fonts** are bundled variable fonts in `res/font` (offline app), declared in `ui/theme/Fonts.kt`.
  Two roles, never mixed: the interface is set in **Geist** (through `Typography`, so use
  `MaterialTheme.typography`, not a `fontFamily`); the reader's text uses the user's reading font
  (`ReaderFont`: Geist, Literata or Atkinson Hyperlegible Next).
- **Logging**: `Log.d(TAG, "functionOrAction | message")` with `private const val TAG = "ClassName"`.
- Composable parameters: required first, then `modifier: Modifier = Modifier`, then optional ones.
  Trailing commas in multi-line parameter lists.
- Mark known shortcuts with `// TODO:` or `// FIX:` and a short reason.

## Git

- Branches off `main`: `feature/<name>`, `fix/<name>`, `docs/<name>`, `chore/<name>`.
  Merged into `main` through pull requests.
- Conventional commits, lowercase, imperative, describing the user-visible result:
  `feat: show the books in the library`, `fix: keep the reading position after rotation`,
  `chore: update agp`, `refactor: ...`, `docs: ...`. Scope only when it helps: `feat(db): ...`.
- Small commits, one change each. Add a body when the why is not obvious.

## Build

```
.\gradlew.bat assembleDebug
.\gradlew.bat testDebugUnitTest
```

Use Android Studio's JDK (`C:\Program Files\Android\Android Studio\jbr`) as `JAVA_HOME` when
running Gradle from a terminal.
