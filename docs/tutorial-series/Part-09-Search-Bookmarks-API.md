# Part 09 — Search Bookmarks API

We add case-insensitive, partial-match search by title. The endpoint is the same `GET /api/bookmarks` — search activates when a non-blank `query` param is present.

## The repository query

A second method in [BookmarkRepository.java](../../bookmarker-api/src/main/java/com/uday/bookmarker/domain/BookmarkRepository.java) wraps the term in `%...%` and lowercases both sides for case-insensitivity:

```java
@Query("""
       SELECT new com.uday.bookmarker.domain.BookmarkDto(b.id, b.title, b.url, b.createdAt)
       FROM Bookmark b
       WHERE LOWER(b.title) LIKE LOWER(CONCAT('%', :query, '%'))
       """)
Page<BookmarkDto> searchBookmarks(String query, Pageable pageable);
```

It returns the same `Page<BookmarkDto>` projection as `findBookmarks`, so pagination behaves identically.

## The service method

[BookmarkService.java](../../bookmarker-api/src/main/java/com/uday/bookmarker/domain/BookmarkService.java) reuses `buildPageable` so the page size and sort order match the listing endpoint:

```java
@Transactional(readOnly = true)
public BookmarksResponse searchBookmarks(String query, int pageNo) {
    Pageable pageable = buildPageable(pageNo);
    Page<BookmarkDto> page = bookmarkRepository.searchBookmarks(query, pageable);
    return BookmarksResponse.from(page);
}
```

## The controller dispatch

The controller picks listing vs. search based on whether `query` is blank — no separate endpoint needed:

```java
@GetMapping
public BookmarksResponse getBookmarks(
        @RequestParam(defaultValue = "") String query,
        @RequestParam(defaultValue = "1") int page) {
    if (query.isBlank()) {
        return bookmarkService.getBookmarks(page);
    }
    return bookmarkService.searchBookmarks(query, page);
}
```

## Try it

```bash
# all bookmarks containing "spring" (any case)
curl -s "http://localhost:8181/api/bookmarks?query=spring&page=1" | jq

# paginated search
curl -s "http://localhost:8181/api/bookmarks?query=docs&page=2" | jq
```

## Tested behavior

The fixture in [BookmarkControllerTest.java](../../bookmarker-api/src/test/java/com/uday/bookmarker/api/BookmarkControllerTest.java) seeds titles `Bookmark Title 1` … `Bookmark Title 15`, so:

- `query=Title 1` matches `1, 10, 11, 12, 13, 14, 15` → 7 results
- `query=Title 9` matches `9` only → 1 result

```java
@ParameterizedTest
@CsvSource({ "Title 1, 7", "Title 9, 1" })
void shouldSearchBookmarksByTitle(String query, int expectedCount) throws Exception {
    mockMvc.perform(get("/api/bookmarks?query=" + query))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.totalElements", equalTo(expectedCount)));
}
```

## Alternative: derived query methods

You don't always have to write JPQL. Spring Data can **derive the query from the method name**. The same search could be written as:

```java
Page<BookmarkDto> findByTitleContainsIgnoreCase(String title, Pageable pageable);
```

Spring Data strips the `findBy` prefix and parses the rest: `Title` → the `title` property, `Contains` → a `LIKE %...%`, `IgnoreCase` → case-insensitive. It generates roughly the same SQL (Hibernate uses `UPPER(...)` rather than `LOWER(...)`, but the result is identical). The [reference docs](https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html) list every supported keyword (`Between`, `LessThan`, `StartingWith`, `And`, `Or`, …).

Which to use? Derived methods are great for simple criteria; an explicit `@Query` (what this repo uses) is clearer once you need a DTO constructor expression or non-trivial logic.

> **Gotcha:** when projecting a derived method straight into a DTO, remove any no-args constructor from the DTO. With both a no-args and an all-args constructor, Hibernate can't decide which to use and fails with a *"No converter found capable of converting from Bookmark to BookmarkDto"* error. The record in [BookmarkDto.java](../../bookmarker-api/src/main/java/com/uday/bookmarker/domain/BookmarkDto.java) has only the canonical (all-args) constructor, so it's safe.

## Alternative: interface-based projections

Instead of a class/record DTO, you can project into an **interface** of getters and let Spring Data supply a proxy:

```java
public interface BookmarkVM {
    Long getId();
    String getTitle();
    String getUrl();
    Instant getCreatedAt();
}

Page<BookmarkVM> findBy(Pageable pageable);  // returns dynamic proxies
```

The getter names must follow JavaBean conventions matching entity properties. Interface projections are the lightest option when you only need to read a subset of fields; this repo uses **class/record-based projections** (the constructor expression) because it pairs naturally with the JPQL. Both are valid — pick per use case.

Next: [Part 10 — Create Bookmarks API](Part-10-Create-Bookmarks-API.md).
