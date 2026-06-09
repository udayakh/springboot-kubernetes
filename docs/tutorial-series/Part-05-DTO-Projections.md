# Part 05 — DTO Projections

Exposing JPA entities directly from controllers leaks persistence details, risks lazy-loading surprises, and couples your API contract to your schema. Instead we project into **records** dedicated to the API boundary.

## The read DTO

[BookmarkDto.java](../../bookmarker-api/src/main/java/com/uday/bookmarker/domain/BookmarkDto.java) is a Java record — compact, immutable, and JSON-friendly:

```java
public record BookmarkDto(Long id, String title, String url, Instant createdAt) {

    static BookmarkDto from(Bookmark bookmark) {
        return new BookmarkDto(
            bookmark.getId(), bookmark.getTitle(),
            bookmark.getUrl(), bookmark.getCreatedAt());
    }
}
```

## Projecting in the query

The repository constructs the DTO **inside the JPQL query** using a constructor expression, so only the needed columns are selected — no full entity hydration:

```java
@Query("""
       SELECT new com.uday.bookmarker.domain.BookmarkDto(b.id, b.title, b.url, b.createdAt)
       FROM Bookmark b
       """)
Page<BookmarkDto> findBookmarks(Pageable pageable);
```

The fully-qualified class name and an argument order matching the record's components are required for the constructor expression to resolve.

## The paginated response wrapper

[BookmarksResponse.java](../../bookmarker-api/src/main/java/com/uday/bookmarker/domain/BookmarksResponse.java) flattens Spring Data's `Page` into a stable, frontend-friendly shape. The `@JsonProperty("isFirst")`/`isLast` annotations stop Jackson from stripping the `is` prefix on boolean record components:

```java
public record BookmarksResponse(
        List<BookmarkDto> data,
        long totalElements, int totalPages, int currentPage,
        @JsonProperty("isFirst") boolean isFirst,
        @JsonProperty("isLast")  boolean isLast,
        boolean hasNext, boolean hasPrevious) {

    public static BookmarksResponse from(Page<BookmarkDto> page) {
        return new BookmarksResponse(
            page.getContent(), page.getTotalElements(), page.getTotalPages(),
            page.getNumber() + 1,                 // 0-based -> 1-based
            page.isFirst(), page.isLast(),
            page.hasNext(), page.hasPrevious());
    }
}
```

Note `page.getNumber() + 1` converts Spring Data's 0-based page index back to the 1-based number the API contract uses.

## Resulting JSON

```json
{
  "data": [ { "id": 1, "title": "...", "url": "...", "createdAt": "..." } ],
  "totalElements": 12,
  "totalPages": 2,
  "currentPage": 1,
  "isFirst": true, "isLast": false,
  "hasNext": true, "hasPrevious": false
}
```

The frontend's [models.ts](../../bookmarker-ui-nextjs/services/models.ts) mirrors this exactly.

## Two flavors of projection

Spring Data supports two projection styles:

- **Class / record based** (what we use here) — a constructor expression in JPQL builds the DTO directly.
- **Interface based** — declare an interface of JavaBean getters and Spring Data returns a dynamic proxy. Lightest when you just need a read-only subset of fields.

[Part 09](Part-09-Search-Bookmarks-API.md) shows the interface variant. Either way, the win is the same: you fetch only the columns you need and skip Hibernate's dirty-checking for read-only data.

> Deepening JPA/Hibernate is worth it — two excellent references are [vladmihalcea.com](https://vladmihalcea.com/tutorials/hibernate/) and [Thorben Janssen's blog](https://thorben-janssen.com/), both with extensive performance-focused tutorials.

Next: [Part 06 — Integration Testing with Testcontainers](Part-06-Integration-Testing-Testcontainers.md).
