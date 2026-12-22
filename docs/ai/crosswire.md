# crosswire.md

## Purpose

Document how we access Bible text, book metadata, and reading position using
the CrossWire integration.

---

## Core APIs

* `BibleRepo` (interface)
  - Use this from ViewModels and coordinators.
  - Avoid calling `CrossWireRepo` directly.
* `BibleRepoImpl`
  - Wraps `CrossWireRepo`.
  - Owns the `PositionController`.
* `BooksInfo`
  - Provides translation metadata and book lists.

---

## PositionController

* Stores current position and language:
  - `bookNumber` (0-based)
  - `chapter` (1-based)
  - `initials` and `language`
* Persists to SharedPreferences.
* Use `changePosition`, `nextChapter`, `previousChapter` to update.
* Use `getArrows(lastChapter)` to compute navigation UI state.

---

## Book and Verse Access

Use `BibleRepo` helpers:

* `getChapterItem(...)` for metadata (book name + chapter).
* `getChapterVerses(...)` for verse text.
* `getBookName(...)` for full/short names.
* `getVerse(...)` and `getVerseByKey(...)` for single verse lookup.

`BibleRepoImpl` clamps chapter requests to the last valid chapter.

---

## Translations and Files

* `changeTranslation(newInitials, lang)` updates translation and language.
* `initializeFiles()` sets the download dir and initializes translation.
* Download dir is under `App.context.getExternalFilesDir(null)/sword`.

---

## Search and Indexes

* `searchResult(query, initials)` uses CrossWire search.
* `checkIndexes(...)` and `checkIndexesByPath(...)` report index readiness:
  - `Pair(created, broken)`
* `changeSearchedVerse(value, term)` updates `searchedVerse` in the repo.

---

## Do / Do Not

* Do access Bible data through `BibleRepo`.
* Do update position via `PositionController` methods, not direct field writes.
* Do keep `bookNumber` 0-based and `chapter` 1-based.
* Do keep translation changes centralized in `changeTranslation(...)`.
* Do not call `CrossWireRepo` from composables.

---

## Files

* `commons/crosswire/BibleRepo.kt`
* `commons/crosswire/BibleRepoImpl.kt`
* `commons/crosswire/BooksInfo.kt`
* `commons/crosswire/PositionController.kt`
