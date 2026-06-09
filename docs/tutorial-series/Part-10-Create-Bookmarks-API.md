# Part 10 — Create Bookmarks API

We add `POST /api/bookmarks` to create bookmarks, with request validation and a proper `201 Created` status.

## The request DTO with validation

[CreateBookmarkRequest.java](../../bookmarker-api/src/main/java/com/uday/bookmarker/domain/CreateBookmarkRequest.java) is a record annotated with Jakarta Validation constraints:

```java
public record CreateBookmarkRequest(
        @NotEmpty(message = "Title is required") String title,
        @NotEmpty(message = "URL is required")   String url
) {}
```

Separating the *create* request from the *read* `BookmarkDto` means clients can't send a client-controlled `id` or `createdAt` — those are server-assigned.

## The service method

[BookmarkService.java](../../bookmarker-api/src/main/java/com/uday/bookmarker/domain/BookmarkService.java) maps the request to a new entity and returns the saved DTO. This method runs in a read-write transaction (the class-level `@Transactional`):

```java
public BookmarkDto createBookmark(CreateBookmarkRequest request) {
    Bookmark bookmark = new Bookmark(request.title(), request.url());
    Bookmark saved = bookmarkRepository.save(bookmark);
    return BookmarkDto.from(saved);
}
```

`createdAt` is set inside the `Bookmark` constructor (`Instant.now()`), and `id` is populated by the sequence on save.

## The controller endpoint

[BookmarkController.java](../../bookmarker-api/src/main/java/com/uday/bookmarker/api/BookmarkController.java) uses `@Valid` to trigger validation and `@ResponseStatus(CREATED)` for the 201:

```java
@PostMapping
@ResponseStatus(HttpStatus.CREATED)
@Operation(summary = "Create a new bookmark")
public BookmarkDto createBookmark(@Valid @RequestBody CreateBookmarkRequest request) {
    return bookmarkService.createBookmark(request);
}
```

When `@Valid` fails, Spring returns an RFC 7807 problem-detail response (enabled by `spring.mvc.problemdetails.enabled=true` in [application.properties](../../bookmarker-api/src/main/resources/application.properties)) with HTTP `400`.

> **Note — error handling options.** This repo uses Spring's built-in `ProblemDetail` support. Without it, the default 400 response dumps the whole stack trace and framework internals — not something you want to expose. Before Spring Boot shipped native RFC 7807 support, the popular choice was the **Zalando `problem-spring-web`** library, which converts exceptions into clean `application/problem+json` responses with a `violations` array naming each invalid field. If you're on an older Spring Boot or want richer problem documents, add `org.zalando:problem-spring-web-starter` and it auto-configures. On Spring Boot 4 the built-in support is enough for this app.

## Try it

```bash
# success -> 201
curl -i -X POST http://localhost:8181/api/bookmarks \
  -H "Content-Type: application/json" \
  -d '{"title": "Uday", "url": "https://uday.in"}'

# missing url -> 400
curl -i -X POST http://localhost:8181/api/bookmarks \
  -H "Content-Type: application/json" \
  -d '{"title": "No URL"}'
```

## Tested behavior

[BookmarkControllerTest.java](../../bookmarker-api/src/test/java/com/uday/bookmarker/api/BookmarkControllerTest.java) asserts both paths:

```java
@Test void shouldCreateBookmarkSuccessfully() // -> 201, echoes title & url
@Test void shouldReturnBadRequestWhenUrlIsMissing() // -> 400
```

Next: [Part 11 — Docker Compose for Local Dev](Part-11-DockerCompose-Local-Dev.md).
