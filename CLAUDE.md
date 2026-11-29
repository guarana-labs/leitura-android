# Leitura (Android)

Android version of Leitura, a reading app for **language learners**: you import books, read them,
and tap words to track how well you know them. The web version lives in
`C:\Users\gabri\Documents\Dev\leitura` (React + Supabase; the vocabulary/dictionary work is on its
`dictionary` branch). Same product, but this app is **fully offline**: no accounts, no backend, no
Supabase. The user imports EPUB files (PDF later), the app extracts everything on the device and
stores it locally.

When a feature already exists on the web, read how it works there first (`git show <branch>:<path>`
in the web repo, no checkout needed), keep the same data model and rules, then make it feel like an
Android app: Material 3, bottom sheets, swipe gestures, FABs, edge-to-edge, immersive reading.

The interface is in **Brazilian Portuguese** (pt-BR strings). Code, comments, commits, docs and
data values (e.g. word statuses stored as `new/familiar/learned/ignored`) are in **English**.

The repository is **public** (`github.com/guarana-labs/leitura-android`) and licensed under the
**GPL v3 or later**, like AnkiDroid (`LICENSE`). The README introduces the app to newcomers first
(pitch, "how it feels to use" with phone screenshots in `docs/images/screenshots/`), technical
details after. Keep it in sync when user-visible features change.

## What exists (as of 2026-11-29)

- **Library** (`library/`): grid/list (remembered), search by title/author, "Continuar lendo",
  long-press actions, book page (title, then the cover beside language/pages/progress tiles,
  Sobre/Índice/Destaques tabs), edit book. While Room loads, a shimmering skeleton of the grid or
  list (`LibrarySkeleton`); covers shimmer while their image decodes (`LocalImage` tells loading
  from "no image", so the drawn cloth cover only shows for books without one).
- **Import** (`import_book/`): real EPUB reading (text, metadata, description, cover, images,
  DRM / fixed-layout / no-text detection), review screen with words-per-page (50–2000) and a page
  preview. Pagination: each chapter starts a page, paragraphs over 1.5 pages are cut between
  sentences, images weigh 0 words and move with the paragraph after them.
- **Reader** (`reader/`): swipe to turn pages (no edge-tap turning), tap blank space for the bars,
  immersive mode, keep screen on. Settings sheet (saved with DataStore): theme
  (Automático/Papel/Sépia/Noite), text size, line spacing, margins, font (Literata default, EB
  Garamond drawn 1.1× to match its size, Atkinson Hyperlegible Next).
- **Highlights** (`highlights/`, drawn and touched in the reader): in every book, a long press on
  a word selects it in green with a handle at each end (drag on, or move a handle, word by word;
  `passageRange` snaps to whole words plus touching punctuation). A dark Copiar | Destacar menu
  floats over it; Destacar shows a quote card (`QuoteCard`: passage in the reader font, "— Author",
  book title) to confirm with Salvar. A tap elsewhere or a page turn drops the selection; one
  paragraph only, no auto-scroll. Saved highlights are green behind the text (only the green
  inside them); a long press on one opens it (Copiar, Remover in error colours). `highlights`
  table: page + paragraph index + character range + text (pages never change after import).
  Paragraph code is split: `ParagraphGeometry` (where words are), `WordDecorations` (drawing),
  `SelectionHandles`, `ParagraphGestures` (one touch handler: handle drag, tap, long press).
- **Vocabulary** (`vocabulary/`): in **English books only**, every word is coloured by status
  (Nova blue, Familiar amber, Aprendida/Ignorada plain; colours per theme in
  `ReaderTheme.wordColors`) and tappable (also in gaps, nearest word within 12 dp). The word sheet
  sets the status (saved at once) and an optional meaning. Words are stored per language
  (`words` table, like the web's `user_words`): never-marked words are implicitly Nova.
- **Dictionary** (`dictionary/`): the user imports WikDict's `en-pt.sqlite3` in Ajustes →
  Dicionários (copied to private storage, indexed, plus a `word_forms` table built from AGID,
  `assets/agid/infl.txt`). The word sheet shows the entries (base forms first, "forma base de…",
  only the senses of the base's part of speech) as plain text: a line per part of speech with each
  translation once, then "Ver os N sentidos" for each translation with its English hints (senses
  grouped by part of speech, same translations merged, hints separated by ✦). Translations aren't
  tappable: the reader writes the meaning. Lookup order: word as written + AGID base forms; suffix rules
  (`EnglishProfile.baseFormCandidates`) only when both found nothing. Single words only (MVP, the
  user's explicit scope): no phrases, names, contractions or sentence context.
- **Main navigation**: bottom bar with Biblioteca, Palavras (saved words: filters by status,
  search, edit with the same sheet) and Ajustes (dictionary).
- **Docs**: `docs/epub-extraction.md` (how EPUBs become pages), `docs/word-rendering.md`
  (how words are found, coloured and tapped) and `docs/dictionary.md` (how a tapped word finds its
  translations, and the limits). Written "3Blue1Brown style": start from the
  question, build the idea step by step, one dark-themed SVG diagram per step (`docs/images/`).
  Keep them in sync when that code changes.

## Next / planned

- **Dictionary, later** (each its own small branch):
  - **Form labels** ("passado de know", "plural de child"): AGID's slot position gives them
    (verbs: past | participle | -ing | 3rd person, or 3 slots when past = participle; nouns: plural;
    adjectives: comparative | superlative). "be" needs a special case (8 slots: was | were | been |
    being | am | are | is | are). Unchanged forms (put, read, cut) get no label. Tested on real
    AGID data: the labels are right. Needs a new `word_forms` column and a re-import.
  - **Sense order**: WikDict's score sometimes hides the right sense (for "left", "partir" is behind
    "Mais 4 sentidos").
  - Compound plurals (servicewomen) find nothing.
  - **Downloadable packs** instead of importing the file (needs public hosting, e.g. Cloudflare R2):
    build one pack per language pair on the computer with WikDict + the `word_forms` table already
    filled + the index, then drop AGID from the app's assets. Never a separate AGID download.
  - Phrases ("give up"), contractions, other languages (German form list like the web's
    LanguageTool data). Optional: a "Traduzir" button using Android's process-text intent.
  - **Do not use dict.cc** (no redistribution). WikDict is CC BY-SA: keep the visible credit.
- **Share a highlight as an image** (like X's tweet screenshots): the goal behind the highlight's
  quote card (`QuoteCard` in `highlights/presentation/components/HighlightSheet.kt`), which must
  stay a self-contained composable so it can be drawn to a bitmap (`rememberGraphicsLayer()` +
  `toImageBitmap()`) and sent to the Android share sheet. Needs: fixed social sizes (1:1, 9:16), no
  scrolling (shrink or cut long passages), its own designed colours instead of the reader theme, a
  small "Leitura" signature. Keep the card aesthetic: it should make people want to share.
- First release (git tag + APK on GitHub) once someone outside can install it.
- Later: backup/restore (export file), "Open with Leitura" (EPUB intent), German language profile,
  PDF import (needs research: `PdfRenderer` has no text extraction on minSdk 30), TalkBack access to
  single words, OFL licence files for the fonts.

## Stack

Kotlin 2.2 (AGP 9.5 built-in Kotlin, no `kotlin-android` plugin), Jetpack Compose (Material 3),
type-safe Navigation Compose, Koin, kotlinx.serialization, Room 2.8 (KSP), DataStore Preferences,
Jsoup. minSdk 30, target/compile 37. Versions live in `gradle/libs.versions.toml`, grouped into
bundles (`compose`, `koin`, `room`). Add new libraries there, never inline in
`app/build.gradle.kts`, and only when a feature needs it.

- Check that a new library doesn't pull a newer `kotlin-stdlib` than 2.3 (Coil 3.6 needs 2.4, so
  images are decoded with `BitmapFactory` instead: `core/presentation/components/LocalImage.kt`).
- Room schemas are exported to `app/schemas` and committed. Changing an entity means bumping the
  version and adding a migration (auto-migrations so far: v1 books/pages → v2 page_images → v3 words → v4 highlights).
- Settings: one DataStore file (`createSettingsDataStore`, single instance in Koin), read through
  per-feature repositories (`ReaderSettingsRepository`, `LibrarySettingsRepository`).

## Architecture

MVVM with MVI-style actions and events, organized by feature with clean layers:

```
br.guaranalabs.leitura_android/
├── LeituraApp.kt            Application, starts Koin with every feature module
├── MainActivity.kt          Only sets the theme and NavigationRoot
├── core/                    Shared by all features
│   ├── data/local/          Room database (books, pages, page_images, words, highlights), DAOs,
│   │                        BookFileStorage (cover/image files), SettingsDataStore
│   ├── data/repository/     RoomBookRepository
│   ├── data/mock/           MockBooks: sample library for previews only (the app starts empty)
│   ├── di/                  coreModule (database, DataStore, repositories)
│   ├── domain/              Book, BookPage (+ PageImage, blocks()), BookLanguage, NewBook, Result, Error
│   ├── navigation/          Route (sealed, @Serializable) and NavigationRoot (NavHost);
│   │                        main sections switch with navigateToSection(MainTab)
│   └── presentation/        components/ (BookCover, BookImage, SearchField, MainNavigationBar…), util/
├── library/                 library, book_detail, edit_book (+ LibrarySettingsRepository)
├── import_book/             data/epub: EpubParser (plain Kotlin + Jsoup, unit-tested),
│                            EpubBookReader, Cover/ImageProcessor; domain: paginate, SourceBlock
├── reader/                  reader screen, ReaderSettingsRepository, WordParagraph (+ ParagraphGeometry,
│                            WordDecorations, SelectionHandles, ParagraphGestures)
├── highlights/              HighlightRepository, domain: passageRange (unit-tested);
│                            components: SelectionMenu(+Popup), HighlightSheet/PreviewSheet, QuoteCard
├── vocabulary/              domain/language: LanguageProfile per language (EnglishProfile only;
│                            languageProfileFor() returns null for others); WordRepository;
│                            presentation/words (Palavras screen), components/WordSheet (shared)
├── dictionary/              WikDictRepository (import, word_forms, lookups), domain: lookUpWord
│                            (the algorithm, unit-tested), presentation/components/DictionarySection
├── settings/                Ajustes screen (dictionary import/remove)
└── ui/theme/
```

Each feature has `data/`, `domain/` (no Android code), `di/` and `presentation/<screen>/` with
`<Screen>State/Action/Event/ViewModel/Screen.kt` and `components/`.

Rules:

- **ViewModel**: `private val _state = MutableStateFlow(XState())` / `val state = _state.asStateFlow()`.
  Update with `_state.update { it.copy(...) }`. Events go through `Channel<XEvent>()` exposed as
  `events = _events.receiveAsFlow()`. A single `fun onAction(action: XAction)` with an exhaustive `when`.
  Persisted values (settings, words): the action saves to the repository and the screen updates from
  the repository's Flow (single source of truth).
- **Screen**: `XScreenRoot` gets the ViewModel with `koinViewModel()`, collects state with
  `collectAsStateWithLifecycle()`, handles events with `ObserveAsEvents` and receives navigation as
  lambdas. `XScreen(state, onAction, modifier)` is stateless and has `@PreviewLightDark` previews.
  Main-section screens take a `bottomBar` slot (filled with `MainNavigationBar` by the Root).
  `NavigationRoot` only wires routes to `ScreenRoot`s.
- **Repositories**: interface in `domain`, implementation in `data`, bound with
  `singleOf(::Impl).bind<Repo>()`. Fallible calls return `Result<T, SomeError>`. Streams are `Flow`.
- **Language-specific logic** (tokenizing, word keys, later dictionary queries) goes in the
  language's `LanguageProfile`, never in the reader or the database code.
- **Strings** in `res/values/strings.xml` (pt-BR), counts with `<plurals>`.
- **Icons**: Material Symbols **Rounded, weight 300** vector drawables in `res/drawable`
  (from github.com/google/material-design-icons `symbols/android/<name>/materialsymbolsrounded/
  <name>_wght300_24px.xml`, with the `?attr/colorControlNormal` tint removed and fill `#FF000000`).
  Downloading new ones needs the user's OK first.
- **Fonts**: interface in **Geist** (via `MaterialTheme.typography`); reader text in the user's
  `ReaderFont` (Literata, EB Garamond, Atkinson Hyperlegible Next). Never mix the two roles; quoted
  book text (the highlight quote card) uses the reader font.
- **Logging**: `Log.d(TAG, "functionOrAction | message")`, `private const val TAG = "ClassName"`.
- Composable parameters: required first, then `modifier: Modifier = Modifier`, then optional ones.
  Trailing commas. Mark shortcuts with `// TODO:` or `// FIX:` and a reason.

## Git and PRs

- Branches off `main`: `feature/<name>`, `fix/<name>`, `docs/<name>`, `chore/<name>`; merged through
  PRs that **the user opens on GitHub**. I prepare the PR title (a conventional-commit line) and a
  short description: one intro sentence, bold-labelled bullets of the main things, and a
  "Not in this PR:" line. Everything is merged up to PR #10 (#6 dictionary, #7 README, #8 GPL, #9 CLAUDE.md,
  #10 UI tweaks: EB Garamond, compact dictionary, book screen, loading shimmer).
- Conventional commits, lowercase, imperative, describing the user-visible result
  (`feat: …`, `fix: …`, `refactor: …`, `style: …`, `docs: …`, `chore: …`).
- **One commit per feature, never grouped**: the history must show what each commit brought. When
  splitting finished work, each commit must compile on its own. What worked well: snapshot the
  index after each finished step (`git add -A; git write-tree`), then rebuild the history in a
  separate `git worktree` with `git read-tree -u --reset <tree>`, building each commit there
  (copy `local.properties` into the worktree; delete it afterwards with a `\\?\` path, the build
  folders exceed Windows' path limit). Check the final tree equals the working copy.
- **Commit only when the user asks.** When correcting a just-made, unpushed commit, prefer amending
  over a fix-up commit. Never push or force-push unless asked. This terminal has no GitHub login:
  the user pushes from GitHub Desktop. Fetching works because the repo is public:
  `$env:GIT_TERMINAL_PROMPT="0"; git -c credential.helper= fetch origin --prune`.
- **Check the current branch before committing** (a commit once landed on `main` by mistake).
- `git` isn't on PATH: prepend
  `C:\Users\gabri\AppData\Local\GitHubDesktop\app-3.7.0\resources\app\git\cmd`.

## Build and test

```
.\gradlew.bat assembleDebug
.\gradlew.bat testDebugUnitTest
.\gradlew.bat installDebug
```

Use Android Studio's JDK as `JAVA_HOME` (`C:\Program Files\Android\Android Studio\jbr`).

Testing on the user's phone (Xiaomi, adb serial `dihqp77x6lnnhytk`, adb at
`%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe`; an emulator may also be listed, so pass `-s`):

- Screenshots: `adb shell screencap -p /sdcard/x.png` then `adb pull` (never redirect binary output).
- Taps work (the user enabled "USB debugging (Security settings)"); find elements with
  `uiautomator dump` (Compose text and content descriptions show up), then `input tap x y`.
- **Never change the phone's settings** (rotation, security…) and never unlock it (ask the user).
  Don't interact with notifications or other apps; avoid looking at personal content.
- The phone holds the user's real books, words and settings: note their state before a test and put
  everything back afterwards (theme, words marked during tests, imports not saved), unless the user
  says it's fine to use the app freely. Even then, don't change many of their words in bulk.
- **Take a screenshot (or dump the UI) before pressing Back**: an extra Back leaves the app, and the
  next taps land on the home screen. Close a sheet with one Back only when it's known to be open.
  Wait ~3 s after launching the app before tapping.
- WikDict's `en-pt.sqlite3` is already in the phone's `Download` folder and imported in the app.
- README screenshots: crop the status bar (top 130 px of 2392, it shows the user's notification
  icons), resize to 720 px wide JPG. Avoid pages with crude passages.
- Render SVG diagrams or images for checking with headless Edge
  (`msedge --headless=new --screenshot=out.png --window-size=W,H file:///…svg`). For SVGs that use
  the app's fonts, copy the `.ttf` next to the SVG and load it with `@font-face`.

## Working with the user

- Explain choices briefly and recommend one option; ask before big or ambiguous design decisions.
- Downloading any file (icons, data) needs explicit OK, stating name, source and size.
- The user tests on the phone and often reports with screenshots; visual polish matters
  (readability, consistent rounded corners, light icons, Material patterns).
- When asked to explain how something works, a "3Blue1Brown style" doc in `docs/` (question first,
  step by step, real data) is what the user likes; for one-off explanations a page or mockup is fine.
- Social media / promo images: colourful and friendly, not corporate; titles in Literata (the
  reader's serif); text in Portuguese. A "Procura-se designer" post was drafted in three
  anime-style versions (manga page, wanted poster, night sky) with an original chibi reader girl.
- The user may continue on a different Claude account: this file is the handover, so keep it
  current at the end of each piece of work.
