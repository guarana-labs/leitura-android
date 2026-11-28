# How the reader colours and taps words

In an English book, every word on the page has a colour that shows its status (Nova, Familiar…),
and tapping a word opens its sheet. It looks simple, and on the website it is: each word is its own
element. In the app it takes a little more thought, because **the app doesn't have word
elements at all**. This document explains, step by step, how we get there anyway.

Everything here lives in one file:
[`WordParagraph.kt`](../app/src/main/java/br/guaranalabs/leitura_android/reader/presentation/reader/components/WordParagraph.kt).
How words are found in the first place (the language profiles) is in
[`EnglishProfile.kt`](../app/src/main/java/br/guaranalabs/leitura_android/vocabulary/domain/language/EnglishProfile.kt).

---

## The puzzle

![A paragraph is one block, not a row of words](images/render-0-problem.svg)

On the website, a paragraph is a `<p>` full of `<span>`s, one per word. The browser knows where
each span is, so colouring a word is a CSS class and knowing which word was tapped is free.

In Compose, a paragraph is **one `Text`**: a single shape that draws all its letters. There is no
"word *beginning*" object on screen: to the system it's just a stretch of the text, nothing you can
style or touch on its own.

So the idea is:

1. find where the words are **in the text** (as positions in the string);
2. ask the layout where those positions **landed on screen** (in pixels);
3. **draw our own rectangles** behind the words, coloured by status;
4. when a finger touches the paragraph, check **which rectangle** it fell in.

That's the whole trick. The rest of this document is each step in detail.

---

## Step 1 · Where are the words in the text?

![Words as positions in the string](images/render-1-tokens.svg)

The language profile splits the paragraph into **words** and **gaps** (spaces, punctuation,
quotes). For English, a word is letters with optional inner apostrophes or hyphens, so `Don't`,
`Alice's` and `rabbit-hole` are single words, and numbers aren't words.

For each word we keep three things:

- where it **starts and ends** in the string (character positions, not pixels yet);
- the text **as written** (`Don't`), shown as the sheet's title;
- its **key** (`don't`), how its status is saved. Capitals and curly apostrophes are folded, so
  `Don't,` on one page and `don't` on another share one status.

Gaps get nothing: no rectangle, no colour, not tappable.

> **When does it run?** Once per paragraph. It depends only on the text and the language, so it is
> remembered (`remember(text, profile)`) and never redone while you read, scroll or change a status.

---

## Step 2 · From positions to pixels

![Asking the layout where each word landed](images/render-2-layout.svg)

Compose measures and lays out the `Text` as usual, then hands us a **`TextLayoutResult`** in
`onTextLayout`. This object knows where every character ended up. For each word we ask it:

| Question | Method | Gives |
|---|---|---|
| Where does the word begin and end, horizontally? | `getHorizontalPosition(start)` and `(end)` | x of its left and right edge |
| Which line is it on? | `getLineForOffset(start)` | line number |
| Where do the letters sit? | `getLineBaseline(line)` | y of the baseline |
| How tall is the line, spacing included? | `getLineTop(line)` / `getLineBottom(line)` | y of the line's top and bottom |

One special case: a word can **wrap**. A hyphenated `rabbit-hole` can end one line and finish on
the next. We notice because its first and last characters are on different lines, and then the
word gets **one rectangle per line**.

> **When does it run?** Whenever the text is laid out again: opening the page, changing the font,
> size, spacing or margins, rotating the phone. **Not** when you change a word's status: the letters
> didn't move, so the rectangles are still right.

---

## Step 3 · Two rectangles per word

![One rectangle to paint, one to touch](images/render-3-two-boxes.svg)

The obvious move would be to colour from the line's top to its bottom. But our lines have generous
spacing (1.65× the font size): colour the full line height and neighbouring lines touch, so the
page turns into solid stripes (left). That's exactly what Compose's built-in background spans do,
and the reason we don't use them.

So each word gets **two** rectangles, both as wide as the word:

- the **coloured box** hugs the letters: from the baseline, **0.85** of the font size up (the
  height of capitals and ascenders) and **0.28** down (descenders like *g* and *y*). It's padded
  1.5 dp on the sides and rounded at 3 dp;
- the **touch area** covers the **full line height**. It's never drawn; it just gives a fingertip
  a bigger target than the letters themselves.

---

## Step 4 · Painting

![Our layer behind, the text on top](images/render-4-paint.svg)

The `Text` draws its letters exactly as it always would. Underneath it, a `drawBehind` paints our
layer. For every rectangle it:

1. looks up the word's **key** in the saved words, which come from the database;
2. picks the colour for the status, **from the current theme** (each reader theme has its own
   blue and amber, see `ReaderTheme.wordColors`). A word with no saved row is Nova. Aprendida and
   Ignorada get no box at all;
3. adds a **dotted underline** if the word has a meaning, and an **outline** if its sheet is open.

> **When does it run?** When anything it reads changes, such as a word's status, the theme, or
> which word is open. It's only drawing: same rectangles, new colours. No measuring, no layout.
> That's why changing a status updates the page instantly.

---

## Step 5 · A tap is a point

![Which rectangle is the point in?](images/render-5-tap.svg)

Each paragraph listens for taps (`detectTapGestures`). A tap arrives as a single point, `(x, y)`
in pixels. To turn it into a word:

1. **Inside a touch area?** Go through the paragraph's rectangles in order and test each one:
   is `left ≤ x ≤ right` and `top ≤ y ≤ bottom`? The first yes is the word **(A)**.
2. **In a gap?** Fingers are wider than spaces and commas. If the point is on a line but between
   words, take the **nearest word on that same line**, if it's within **12 dp** **(B)**.
3. **Neither?** It wasn't a word tap. The tap is passed on as "blank", and the bars show or hide
   **(C)**. Taps in the margins and between paragraphs never reach a paragraph at all; the page's
   own listener catches them and does the same.

The word found is sent as written (`Choo`); the ViewModel normalizes it into the key and opens the
sheet.

**Isn't checking every rectangle slow?** A long paragraph has about 150 words, so about 600 number
comparisons, which takes a few microseconds. It happens once per tap, never while scrolling or
drawing. There's no need for anything cleverer.

Swipes aren't taps, so the pager still turns pages normally.

---

## Putting it together

| When | What runs | Cost |
|---|---|---|
| A paragraph appears | Step 1: split into words, keep positions and keys | once, remembered |
| The text is laid out (open, font, size, spacing, margins, rotation) | Step 2 + 3: compute the rectangles | per layout |
| A status, the theme or the open word changes | Step 4: repaint the boxes | drawing only |
| A finger taps | Step 5: find the rectangle under the point | a few µs per tap |

## Why not spans, like the website?

Compose can attach styles and click handlers to ranges of text (`AnnotatedString`,
`LinkAnnotation`). We don't, because:

- a background span fills the **whole line height**, so the page becomes stripes (Step 3);
- we also need the dotted underline and the outline, which spans can't draw well (an underline
  always has the text's own colour);
- 400 words on a page would mean 400 annotations with their own handling. Here it's one `Text`,
  one drawing pass and one tap listener per paragraph.

## Known limits

- **TalkBack** (Android's screen reader) reads each paragraph as one item. It can't move word by
  word, so a blind user can't open a word's sheet yet. Exposing each word to accessibility (or
  offering a "mark words" action per paragraph) is a possible next step.
- **Right-to-left scripts** (Arabic, Hebrew) aren't considered in the rectangle positions. They have
  no language profile yet anyway, so their text is shown plain.
- Only languages **with a profile** get coloured, tappable words: English, for now.
