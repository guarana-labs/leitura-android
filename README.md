# Leitura

**Learn a language by reading the books you actually want to read.**

Leitura is an Android reading app for language learners. Import a book in the language you're
learning, read it in a calm, distraction-free reader, and tap any word you don't know: you see
what it means, write it down in your own words, and mark how well you know it. Every word you
mark stays coloured across all your books, so page by page you watch the unknown words fade and
the text become yours.

It works entirely on your phone. No account, no subscription, no internet needed while you read.

<p align="center">
  <img src="docs/images/screenshots/library.jpg" width="260" alt="Library with book covers and a Continuar lendo card">
  &nbsp;
  <img src="docs/images/screenshots/reader-paper.jpg" width="260" alt="A book page with words highlighted by status">
  &nbsp;
  <img src="docs/images/screenshots/word-sheet.jpg" width="260" alt="Word sheet for sauntered, showing its base form saunter and the translation passear">
</p>

> [!NOTE]
> Leitura is a work in progress. It currently supports **English books** for **Brazilian Portuguese
> speakers** (the app's interface is in Portuguese). More languages are planned.

---

## How it feels to use

### 1. Bring your own books

Pick an EPUB file from your phone, Downloads or Drive. Leitura reads it on the device: title,
author, cover, chapters, images and description. Before saving, you choose how much text goes on a
page (from a few lines to a dense page) and preview the result. Books with DRM or fixed layouts
(comics, picture books) are detected and explained instead of failing silently.

<p align="center">
  <img src="docs/images/screenshots/book.jpg" width="260" alt="Book page with a blurred cover header, language, page count and progress">
</p>

### 2. Read without distractions

Pages turn with a swipe. The bars hide while you read and come back with a tap. Make the page
yours: paper, sepia or night themes (or follow the system), three typefaces chosen for long
reading, text size, line spacing and margins. The screen stays on, and the book reopens exactly
where you stopped.

<p align="center">
  <img src="docs/images/screenshots/reading-settings.jpg" width="260" alt="Reading settings: theme, text size, line spacing, margins and font">
  &nbsp;
  <img src="docs/images/screenshots/reader-sepia.jpg" width="260" alt="A page in the sepia theme">
  &nbsp;
  <img src="docs/images/screenshots/reader-night.jpg" width="260" alt="A page in the night theme">
</p>

### 3. Tap the words you don't know

In an English book, every word is quietly coloured by how well you know it:

| Status | Meaning | On the page |
|---|---|---|
| **Nova** (new) | Never marked | soft blue |
| **Familiar** | You've seen it, still learning | soft amber |
| **Aprendida** (learned) | You know it | plain text |
| **Ignorada** (ignored) | Names, numbers, words you don't care about | plain text |

Tap a word and a sheet opens: set its status, and read its translations. Tap one to keep it as
your meaning, or write your own. Words with a meaning get a dotted underline, so a glance at the
page tells you where you left notes.

<p align="center">
  <img src="docs/images/screenshots/word-sheet-night.jpg" width="260" alt="The word sheet in the night theme">
</p>

### 4. An offline dictionary that understands word forms

Dictionaries only list base words: there is a *child* but no *children*, a *be* but no *was*.
Leitura knows the forms of English words, so tapping **saw** shows the verb **see** (ver,
enxergar) first and the noun *saw* (serra) after it, and **children** goes straight to **child**
(criança). The dictionary is a free download (Wiktionary data via WikDict) imported once in
Ajustes; after that it works offline.

<p align="center">
  <img src="docs/images/screenshots/dictionary.jpg" width="260" alt="Tapping earliest shows its base form early, with senses grouped by part of speech">
</p>

### 5. Watch your vocabulary grow

The **Palavras** tab lists every word you've marked, with filters by status and a search across
words and meanings. Edit any of them from there with the same sheet you use while reading.

<p align="center">
  <img src="docs/images/screenshots/words.jpg" width="260" alt="Palavras: saved words with status dots, meanings and filters">
</p>

---

## Roadmap

- Downloading the dictionary from inside the app
- Labels like "passado de know" for word forms
- Backup and restore of your words
- "Open with Leitura" for EPUB files
- More languages (German first), PDF import

Leitura also has a [web version](https://github.com/guarana-labs/leitura-web); this app is its
offline, Android-native sibling.

---

## For developers

### Tech stack

| Layer | Technology |
|---|---|
| Language | Kotlin 2.2 |
| UI | Jetpack Compose, Material 3 |
| State | MVVM with MVI-style actions and events, Kotlin Flows |
| Navigation | Navigation Compose (type-safe routes) |
| Dependency injection | Koin |
| Storage | Room (books, pages, words), DataStore (settings), plain SQLite (dictionary) |
| EPUB parsing | Jsoup |

Minimum Android version: 11 (API 30).

### Architecture

The code is organized by feature (`library`, `import_book`, `reader`, `vocabulary`, `dictionary`,
`settings`), each split into `data`, `domain` and `presentation` layers, with shared pieces in
`core`. Every screen follows the same pattern: a `State`, `Action`s from the UI, one-off `Event`s,
a `ViewModel`, and a stateless screen with previews. Language-specific rules (how to find words,
how to normalize them, how to find their base form) live in one `LanguageProfile` per language.

### How the interesting parts work

Each of these is written to be read without knowing the code, step by step with diagrams:

- [How an EPUB becomes pages](docs/epub-extraction.md)
- [How the reader colours and taps words](docs/word-rendering.md)
- [How a tapped word finds its translations](docs/dictionary.md)

### Building

Open the project in Android Studio and run it, or from a terminal:

```
./gradlew assembleDebug        # build
./gradlew testDebugUnitTest    # unit tests
./gradlew installDebug         # install on a connected device
```

### Credits

- Dictionary data: [Wiktionary](https://www.wiktionary.org/) via [WikDict](https://www.wikdict.com/),
  CC BY-SA 4.0
- English word forms: [AGID](http://wordlist.aspell.net/agid-readme/), © Kevin Atkinson
  (licence in `app/src/main/assets/agid/README.txt`)
- Typefaces: Geist, Literata and Atkinson Hyperlegible Next, under the SIL Open Font License

## License

Leitura is free software, licensed under the [GNU General Public License v3.0](LICENSE) or (at
your option) any later version, like [AnkiDroid](https://github.com/ankidroid/Anki-Android). You
can use, study, share and change it; apps built from it must be released under the same licence.

The data and fonts listed in the credits keep their own licences.
