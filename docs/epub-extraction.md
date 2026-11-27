# How Leitura reads an EPUB

An EPUB looks like a book, but underneath it is a website in a zip file: a pile of HTML pages,
images and stylesheets, written by hundreds of different tools, each with its own habits. Leitura
wants something much simpler from it: **a list of pages, each one a few paragraphs of plain text
with some images in between.**

This document explains how we get from one to the other. Nothing here is about storage or screens,
only about the algorithm itself. The idea is to build it up the way you would discover it: start with
the obvious approach, see where it breaks, and fix it.

The code lives in [`EpubParser.kt`](../app/src/main/java/br/guaranalabs/leitura_android/import_book/data/epub/EpubParser.kt)
(reading) and [`paginate.kt`](../app/src/main/java/br/guaranalabs/leitura_android/import_book/domain/paginate.kt)
(pages). Both are plain Kotlin with no Android code, and are covered by unit tests.

![Overview: a zip, its reading order, blocks, sections, pages](images/epub-0-overview.svg)

There are four moves:

1. **Find** which HTML documents make up the book, and in which order.
2. **Walk** each document and turn it into a flat list of *blocks*: paragraphs and images.
3. **Group** the blocks by the document they came from (a chapter file, usually).
4. **Fill** pages with those blocks, a word budget at a time.

---

## Move 1 · Finding the reading order

The first surprise: an EPUB doesn't tell you its chapters directly. You follow a little treasure hunt.

![The zip, the OPF and the reading order](images/epub-1-reading-order.svg)

- `META-INF/container.xml` is always in the same place, and it has one job: pointing to the
  **package file** (the OPF), wherever the book's author put it.
- The OPF has two lists that matter:
  - the **manifest**: every file in the book, each with an `id`, a path and a media type;
  - the **spine**: the reading order, as a list of manifest `id`s.

Walking the spine gives the documents to read, in order. A spine entry is skipped when:

| It is… | because… |
| --- | --- |
| marked `linear="no"` | the book itself says it's outside the reading flow (pop-up notes, answers…) |
| not HTML | there is nothing to read in it |
| the EPUB 3 navigation document (`properties="nav"`) | it's a table of contents, not text |
| missing from the zip | broken books exist; we read what is there |

Paths in the manifest are relative to the OPF, may contain `%20`, `../`, `#anchors`… We resolve them
the way a browser resolves a link: drop the anchor, decode `%XX`, then walk the `..` and `.` segments.

Two more things come out of the OPF:

- **The cover:** the manifest item marked `cover-image` (EPUB 3), or the one named by
  `<meta name="cover">` (EPUB 2). It becomes the book's cover, so it is never repeated inside the text.
- **Metadata:** the first non-empty `title`; every `creator` ("Carroll, Lewis" becomes "Lewis
  Carroll"); the first `language`; the `description`, with any HTML stripped out.

> **A guard before everything.** If the zip has a `META-INF/rights.xml`, or its `encryption.xml`
> encrypts anything other than fonts, the text is locked by DRM. We stop right there with "protected".
> Fonts are the exception: many normal books obfuscate them, and that's harmless for us.

---

## Move 2 · Walls and a bucket

Now the heart of it. We have one HTML document, and we want paragraphs.

**First idea:** every `<p>` is a paragraph. That works on clean books, and fails on real ones.
Real books have text sitting directly inside a `<div>`, paragraphs made of `<span>`s, line breaks made
with `<br/>`, lists, table cells, headings, and scripts. We need a rule that doesn't care how the HTML
was written.

**The rule we use:** picture the document as a stream of text, read from start to end. Some tags are
**walls** (the *block* elements: `p`, `div`, `h1`–`h6`, `li`, `blockquote`, `td`, `section`, …). Text
pours into a **bucket**. Every time the reader hits a wall (opening *or* closing), the bucket is emptied,
and whatever it held becomes one paragraph.

![Walls and a bucket](images/epub-2-walls.svg)

That one rule explains every case:

- **Inline tags** (`<em>`, `<span>`, `<a>`, `<sup>`) aren't walls, so their text simply pours into
  the bucket with the text around it. Italics don't split a sentence.
- **Loose text** inside a container (`Loose text` and `More text` above) still ends up in the bucket,
  and a wall eventually empties it. It's never lost.
- **Nested blocks** (`<li><p>…</p></li>`) are just more walls. An empty bucket produces nothing, so
  extra walls are harmless.
- **`<br/>`** is not a wall. It pours a single space, so a line break inside a paragraph doesn't
  make two paragraphs.
- **Things that are never reading text** are skipped whole: `<head>`, `<title>`, `<script>`,
  `<style>`, `<noscript>`, `<template>`, and `<svg>` (except the images inside it, see below).

When the bucket is emptied, its text is cleaned up:

- every kind of space (tabs, newlines, non-breaking spaces, thin spaces…) collapses to one space;
- invisible characters (soft hyphens, zero-width spaces, byte-order marks) and control characters
  are removed;
- the ends are trimmed. If nothing is left, there's no paragraph.

In code, the whole walk is a dozen lines:

```text
walk(node):
    text node         → pour its text into the bucket
    <img> or <image>  → put it in the waiting room (next section)
    <svg>             → put the <image>s inside it in the waiting room
    skipped element   → ignore it and everything inside
    <br>              → pour a space
    wall              → empty the bucket, walk the children, empty the bucket
    anything else     → walk the children
```

> **Parsing note.** A file declared as XHTML is parsed as XML, everything else as HTML. This matters:
> read as HTML, a self-closing `<title/>` would swallow the rest of the page as its title.

---

## Images: a second bucket

Images can't go in the text bucket, but where should they go? Look at this one:

![Images wait in a second bucket](images/epub-3-images.svg)

The image sits *in the middle* of a sentence. If we emitted it where it appears, the sentence would
be cut in two around a picture. So images go to a **waiting room** instead, and when a wall empties
the buckets, the waiting room comes out **first**, then the paragraph:

```text
empty the buckets:
    1. every image in the waiting room, in order
    2. the paragraph in the text bucket (if any)
```

The result: **an image always comes right before the paragraph it was found in.** Figures need no
special case. The `<figcaption>` wall lets the image out, and then the caption becomes the next
paragraph.

An image is let in only if:

- its source isn't inline data (`data:…`);
- its file exists in the zip;
- it's an image (by the manifest's media type, or by its extension);
- it isn't the cover.

Its `alt` text is kept only when it says something. "Imagem 3", "cover" or "fig_03.jpg" are dropped.

---

## Move 3 · Sections

Each spine document becomes a **section**: the list of blocks it produced. A document that produced
nothing (an empty page, a cover page holding only the cover) is dropped.

Then one last check: if no section contains any text, there is nothing to read. Images alone don't
make a book for Leitura, so the import fails with "no text".

After reading, each image is prepared to be shown (shrunk if it's very wide). Any image the phone
can't decode, an SVG for example, is dropped at this point, along with any section it leaves empty.

---

## Move 4 · Filling pages

Now we have sections of blocks, and the user's choice of **words per page** (400 by default). Filling
pages works like packing boxes:

![Filling pages](images/epub-4-pages.svg)

1. Take the paragraphs in order and add each one to the current page.
2. If the next paragraph would push the page over the budget, close the page and start a new one.
   (A paragraph is never cut just to fill a page exactly.)
3. Every section starts on a new page, even if the last one has room. Chapters begin on a fresh page,
   as in a printed book.
4. A paragraph bigger than a page still fits: it simply gets a page to itself.

**The exception for giant paragraphs.** Some books (often badly converted ones) put a whole chapter
in a single `<p>`. That would make one endless page. So a paragraph longer than **1.5 pages** is
first cut into parts at sentence ends: a `.`, `!`, `?` or `…`, plus any closing quotes or brackets,
followed by a space. The parts are regrouped to fill up to one page each. Gluing the parts back together
gives the original paragraph exactly; nothing is lost or reordered.

Why 1.5 and not 1? Because a paragraph only slightly longer than a page reads better whole on one
slightly long page than cut in two.

---

## Where an image lives on a page

Images take part in pages, but they **weigh 0 words**. They never push text to the next page.

![Where an image lives on a page](images/epub-5-image-position.svg)

A page is stored as two lists: its paragraphs, and its images. Each image records `before`: how many
paragraphs were already on the page when it arrived. On screen, each image is shown right before
paragraph number `before`, or at the end of the page when `before` is past the last paragraph.

One subtlety: a figure is usually an image followed by its caption. If the caption doesn't fit and
opens the next page, the image would be left behind at the bottom of the previous page, separated
from its caption. So when a paragraph starts a new page, **any image waiting right before it moves
with it**, to the top of the new page (`before = 0`).

---

## What we deliberately don't do (yet)

- **Footnotes stay in the text.** Note markers (`¹`) and note bodies are read like any other text.
- **EPUB 2 tables of contents** are usually a normal HTML page in the spine, with nothing to say it's
  a table of contents, so they are imported as text. (EPUB 3's `nav` is detected and skipped.)
- **Headings are plain paragraphs.** There is no chapter structure, only pages.
- **SVG images are dropped**, because Android can't decode them without an extra library.
- **Fixed-layout books** (comics, picture books) are read the same way, with a warning that their text
  may not split well.

## Worked example

```html
<body>
  <h1>Chapter 1</h1>
  <div class="intro">It began <em>quietly</em>.<p>The rabbit ran.</p></div>
  <figure><img src="map.png" alt="Map"/><figcaption>The map.</figcaption></figure>
  <script>analytics()</script>
</body>
```

| Step | Bucket | Waiting room | Emitted |
| --- | --- | --- | --- |
| `<h1>` wall | – | – | – |
| text "Chapter 1" | Chapter 1 | – | – |
| `</h1>` wall | – | – | ¶ Chapter 1 |
| `<div>` wall, then text + `<em>` text | It began quietly. | – | – |
| `<p>` wall | – | – | ¶ It began quietly. |
| `</p>` wall | – | – | ¶ The rabbit ran. |
| `<figure>`, then `<img>` | – | map.png | – |
| `<figcaption>` wall | – | – | 🖼 map.png |
| `</figcaption>` wall | – | – | ¶ The map. |
| `<script>` | skipped | – | – |

Five blocks: three paragraphs, the image, its caption. With 400 words per page they all fit on one page,
with `map.png` stored as `before = 3`, right before "The map.".
