# How a tap finds a meaning

You tap **children** in a book. How does the app know to show *criança, filho*? This document walks
through the data we have, why it can't answer that question alone, the piece we add to fix it, and
what still won't work.

The scope is deliberately small (MVP): **one tapped word → its translations**, with the part of
speech when the dictionary has it. Phrases ("gave up"), names and context are out of scope: tapping
*gave* looks up *gave*, whatever comes next.

Code:
[`WordLookup.kt`](../app/src/main/java/br/guaranalabs/leitura_android/dictionary/domain/WordLookup.kt)
(the algorithm),
[`WikDictRepository.kt`](../app/src/main/java/br/guaranalabs/leitura_android/dictionary/data/WikDictRepository.kt)
(the file and its tables),
[`Agid.kt`](../app/src/main/java/br/guaranalabs/leitura_android/vocabulary/domain/language/Agid.kt) and
[`EnglishProfile.kt`](../app/src/main/java/br/guaranalabs/leitura_android/vocabulary/domain/language/EnglishProfile.kt)
(English forms and rules).

---

## 1 · The data we have: WikDict

WikDict is a free dictionary built from Wiktionary. The English → Portuguese file is one SQLite
database (`en-pt.sqlite3`, 12.7 MB, from download.wikdict.com). The user imports it once in
**Ajustes → Dicionários**; after that it works offline.

| | |
|---|---|
| English words (headwords) | 68,427 |
| Senses, each with translations | 95,345 |
| Of those, phrases with spaces ("give up") | 18,055 |

The table that matters is `translation`: one row per **sense** of a word. The real rows for *child*:

| written_rep | lexentry | sense | trans_list |
|---|---|---|---|
| child | eng/child__Noun__1 | a minor | criança \| menino \| menina \| miúdo |
| child | eng/child__Noun__1 | son or daughter; someone's child | criança \| filho \| filha |
| child | eng/child__Noun__1 | (computing) object which has a subservient… | filho |

- `written_rep`: the word itself, what we search for.
- `lexentry`: hides the part of speech (`Noun`), shown as *substantivo*.
- `sense`: a short English hint of which meaning this is.
- `trans_list`: the Portuguese translations, separated by `|`. They become the tappable chips.

Finding a meaning is one question to the database: *every row where `written_rep` is this word*.
WikDict files come without indexes, so on import the app adds one (ignoring capitals, since our word
keys are lowercase and WikDict writes "English"). With it, a lookup reads a handful of rows instead
of all 95,345.

---

## 2 · The problem: a dictionary only lists base forms

A printed dictionary has *child*, not *children*. It has *be*, not *is*, *was* or *been*. WikDict is
the same: Wiktionary's pages for *children* only say "plural of child" and carry no translations,
so WikDict leaves them out. In the whole file, only 6 senses mention "plural of" or "past tense of".

Looking up the words of a normal page directly gives three kinds of results:

- **Found** (base forms): *child, be, go, see, work, happy, mouse, study*.
- **Missing** (inflected forms): *is, was, were, been, children, mice, feet, went, ran, worked,
  books, happier*.
- **Misleading** (found, but as a different word): *works* → fábrica, *leaves* → folhagem,
  *left* → esquerdo, *studies* → análise. The "he works" or "she left" meaning never shows up.

So a plain lookup fails on most verbs and plurals, exactly where a learner needs help. We need a
way from the word on the page to the word in the dictionary.

---

## 3 · The missing piece: from form to base

Linguists call the base form the **lemma**: *children → child*, *been → be*, *ran → run*. We find it
two ways.

### Way A · A table of word forms (AGID)

AGID (Automatically Generated Inflection Database, wordlist.aspell.net) lists every English base
word with its inflected forms. It ships inside the app (`assets/agid/infl.txt`, 3.5 MB, 112k lines,
with its licence in `README.txt`). Real lines:

```
go V: went | gone | going | goes
be V: was | were | been | being | am | are | is
see V: saw | seen | seeing | sees
leave V: left | leaving | leaves
child N: children
mouse N: mice
leaf N: leaves
```

On import, the app flips it into a `word_forms` table (form → base, with the part of speech) inside
the dictionary copy, keeping only pairs whose base is in WikDict:

| form | base | part of speech |
|---|---|---|
| went | go | verb |
| been | be | verb |
| children | child | noun |
| saw | see | verb |
| left | leave | verb |
| leaves | leaf | noun |
| leaves | leave | verb |

This is what answers the irregular cases: no rule could guess that *been* comes from *be*. AGID also
lists regular forms (*worked*, *works*), so most words never need Way B.

The part of speech matters: *saw* is a form of the **verb** *see*, so the sheet shows only the verb
senses of *see* (ver, entender), not the noun "diocese". And a base with no senses of that part of
speech is dropped: AGID calls *worker* an adjective form of *work*, WikDict's *work* has no
adjective senses, so nothing wrong shows up.

Parsing follows the website's `src/lib/dictionary/agid.ts`: archaic forms (*wast*, *art*) and forms
AGID marks as doubtful are left out.

### Way B · Spelling rules, as a fallback

For words AGID doesn't know, English spelling rules guess candidates (`EnglishProfile.baseFormCandidates`):

- `-s`, `-es`: books → book, boxes → box
- `-ies → y`, `-ied → y`: studies → study, tried → try
- `-ves → f / fe`: knives → knife
- `-ed`, `-ing`, `-er`, `-est`, with or without a final e, or a doubled consonant: worked → work,
  making → make, running → run, bigger → big
- `-ier`, `-iest`, `-ily → y`: happier → happy; `-ly`: quickly → quick
- possessive `'s`: Alice's → Alice

Rules over-guess: *making* gives *mak* and *make*. The dictionary is the filter: only candidates
that are real headwords survive.

Rules can also be wrong in a way the filter doesn't catch: *news* minus *-s* is *new*, a real word.
That's why rules run **only when nothing else found anything**. *news* has its own entry, so the
rules never get a say.

---

## 4 · The lookup, step by step

1. **Make the key.** Lowercase, curly apostrophes folded: *Children* → `children` (the same key word
   statuses are saved under).
2. **Look up the word as written.** `children`: nothing. (For *saw*: the tool, "to cut", "proverb".)
3. **Look up its base forms.** `word_forms`: `children` → child (noun). WikDict's *child*, noun
   senses: criança, filho.
4. **Rules, only if steps 2 and 3 found nothing.** Keep the guesses WikDict has.
5. **Show.** Base forms first, labelled *forma base de children*, then the word as written. Both
   empty: "Nada encontrado no dicionário".

```kotlin
fun lookUpWord(key: String, source: DictionarySource, baseFormCandidates: (String) -> List<String>): List<DictionaryEntry> {
    val exact = source.entries(key)                                  // "children": none
    val baseEntries = source.basesOf(key)                            // child (noun)
        .groupBy({ it.base }, { it.partOfSpeech })
        .flatMap { (base, kinds) -> source.entries(base).onlySensesOf(kinds).asBaseOf(key) }
    if (exact.isNotEmpty() || baseEntries.isNotEmpty()) return baseEntries + exact
    return baseFormCandidates(key).flatMap { source.entries(it).asBaseOf(key) }   // fallback
}
```

### Real words, traced

| Tapped | WikDict, as written | Form table | Rules | Sheet shows |
|---|---|---|---|---|
| worked | nothing | work | not needed | **work** trabalhar |
| children | nothing | child | not needed | **child** criança, filho |
| been | nothing | be | not needed | **be** ser, estar |
| mice | nothing | mouse | not needed | **mouse** rato, camundongo |
| saw | serra, serrar, provérbio | see (verb) | not needed | **see** ver, enxergar, then *saw* |
| left | esquerdo | leave (verb) | not needed | **leave** deixar, partir, then *left* |
| leaves | folhagem | leaf, leave | not needed | **leaf** folha, **leave** deixar, then *leaves* |
| studies | análise | study | not needed | **study** estudar, then *studies* |
| blogged | nothing | nothing (if AGID lacks it) | blog ✓ | **blog** blogar |
| Alice | nothing | nothing | nothing | Nada encontrado |

---

## 5 · What it can't do

**It doesn't read the sentence.** The lookup sees one word. *leaves* in "the tree leaves" and in
"she leaves early" get the same sheet (leaf, leave, leaves), so every candidate is shown and the
user picks. Base forms first is a guess that's usually right, not a decision. LinguaCafe gets context
by running spaCy (a Python language model) on a server at import; we have no server and can't run
spaCy on the phone. A small on-device tagger would be a separate project.

Out of scope for the MVP, on purpose:

- **Phrases**: "gave up" looks up *gave* or *up*, never "give up", although WikDict has 18,055
  phrase entries.
- **Contractions**: *don't*, *she's*, *I'll* usually find nothing.
- **Names and rare words**: *Alice*, places and very technical words aren't in WikDict. The user can
  still type their own meaning.
- **Translation quality**: WikDict lines up translations across Wiktionary languages automatically.
  Most are good; some are odd (*be* → "a"). Senses are sorted by WikDict's own score.
- **English only**: each language needs its own dictionary and form list. The website does German
  with LanguageTool's data, so the same shape (a `wordFormsAsset` in the language profile) works.

---

## 6 · The pieces

| Data | Where it comes from | Job |
|---|---|---|
| WikDict en-pt | imported by the user (Ajustes → Dicionários), copied to `files/dictionaries/en.sqlite3` | translations, CC BY-SA (credit shown in Ajustes and the sheet) |
| `word_forms` | built on import from `assets/agid/infl.txt` (AGID, © Kevin Atkinson, permissive licence) | form → base word |
| Spelling rules | code in `EnglishProfile`, unit-tested | fallback for words AGID doesn't know |

Importing takes a few seconds: copying 12.7 MB, adding the index, and reading AGID's 112,000 lines
into `word_forms`. Removing the dictionary deletes the copy; the user's words and meanings stay.
