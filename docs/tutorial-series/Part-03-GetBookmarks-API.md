# Part 03 — Get Bookmarks API

We build the first endpoint: `GET /api/bookmarks` with pagination. This introduces the entity, repository, service, and controller layers.

## The entity

[Bookmark.java](../../bookmarker-api/src/main/java/com/uday/bookmarker/domain/Bookmark.java) maps to the `bookmarks` table. It uses a sequence generator so IDs are assigned predictably:

```java
@Entity
@Table(name = "bookmarks")
public class Bookmark {

    @Id
    @SequenceGenerator(name = "bookmark_id_seq_gen", sequenceName = "bookmark_id_seq")
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "bookmark_id_seq_gen")
    private Long id;

    @Column(nullable = false) private String title;
    @Column(nullable = false) private String url;
    @Column(name = "created_at") private Instant createdAt;

    protected Bookmark() {}

    public Bookmark(String title, String url) {
        this.title = title;
        this.url = url;
        this.createdAt = Instant.now();
    }
    // getters...
}
```

The `protected` no-arg constructor satisfies JPA while the public constructor enforces required fields. There are deliberately no setters — the entity is effectively immutable after creation.

## The repository

[BookmarkRepository.java](../../bookmarker-api/src/main/java/com/uday/bookmarker/domain/BookmarkRepository.java) extends `JpaRepository`. The list query projects directly into a DTO (covered in [Part 05](Part-05-DTO-Projections.md)):

```java
public interface BookmarkRepository extends JpaRepository<Bookmark, Long> {

    @Query("""
           SELECT new com.uday.bookmarker.domain.BookmarkDto(b.id, b.title, b.url, b.createdAt)
           FROM Bookmark b
           """)
    Page<BookmarkDto> findBookmarks(Pageable pageable);
}
```

Returning `Page<...>` makes Spring Data run a `count` query and populate pagination metadata.

## The service

[BookmarkService.java](../../bookmarker-api/src/main/java/com/uday/bookmarker/domain/BookmarkService.java) holds the page size and builds the `Pageable`. Note the 1-based page number from the client is converted to Spring Data's 0-based index, and results sort by `createdAt DESC`:

```java
@Service
@Transactional
public class BookmarkService {
    private static final int PAGE_SIZE = 10;
    private final BookmarkRepository bookmarkRepository;

    @Transactional(readOnly = true)
    public BookmarksResponse getBookmarks(int pageNo) {
        Pageable pageable = buildPageable(pageNo);
        Page<BookmarkDto> page = bookmarkRepository.findBookmarks(pageable);
        return BookmarksResponse.from(page);
    }

    private Pageable buildPageable(int pageNo) {
        int page = Math.max(0, pageNo - 1);
        return PageRequest.of(page, PAGE_SIZE, Sort.by(Sort.Direction.DESC, "createdAt"));
    }
}
```

## The controller

[BookmarkController.java](../../bookmarker-api/src/main/java/com/uday/bookmarker/api/BookmarkController.java) exposes the endpoint. The single `GET` mapping handles both listing and search via an optional `query` param (search lands in [Part 09](Part-09-Search-Bookmarks-API.md)):

```java
@RestController
@RequestMapping("/api/bookmarks")
public class BookmarkController {

    @GetMapping
    public BookmarksResponse getBookmarks(
            @RequestParam(defaultValue = "") String query,
            @RequestParam(defaultValue = "1") int page) {
        if (query.isBlank()) {
            return bookmarkService.getBookmarks(page);
        }
        return bookmarkService.searchBookmarks(query, page);
    }
}
```

## Try it

```bash
curl -s "http://localhost:8181/api/bookmarks?page=1" | jq
```

Next: [Part 04 — Flyway Migrations](Part-04-Flyway-Migrations.md).
