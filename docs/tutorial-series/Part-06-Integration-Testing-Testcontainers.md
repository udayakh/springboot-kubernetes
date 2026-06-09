# Part 06 — Integration Testing with Testcontainers

We test the API against a **real PostgreSQL 16** spun up in Docker by Testcontainers — not an in-memory substitute. This catches dialect-specific bugs that H2 would hide.

## Dependencies

From [pom.xml](../../bookmarker-api/pom.xml):

```xml
<dependency>
    <groupId>org.testcontainers</groupId>
    <artifactId>junit-jupiter</artifactId>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.testcontainers</groupId>
    <artifactId>postgresql</artifactId>
    <scope>test</scope>
</dependency>
```

## The test class

[BookmarkControllerTest.java](../../bookmarker-api/src/test/java/com/uday/bookmarker/api/BookmarkControllerTest.java) uses the Testcontainers **JDBC URL** trick — the `tc:` URL scheme lets Testcontainers manage the container with zero boilerplate:

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:tc:postgresql:16-alpine:///appdb"
})
class BookmarkControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired BookmarkRepository bookmarkRepository;
```

The `jdbc:tc:postgresql:16-alpine:///appdb` URL starts a `postgres:16-alpine` container on demand. Flyway then runs the migrations against it just like in production.

## Deterministic fixtures

Each test starts from a clean, known dataset of 15 bookmarks:

```java
@BeforeEach
void setUp() {
    bookmarkRepository.deleteAllInBatch();
    List<Bookmark> bookmarks = IntStream.rangeClosed(1, 15)
        .mapToObj(i -> new Bookmark("Bookmark Title " + i, "https://www.bookmark" + i + ".com"))
        .toList();
    bookmarkRepository.saveAll(bookmarks);
}
```

## Parameterized pagination test

With 15 rows and a page size of 10, page 1 has 10 items and page 2 has 5. The CSV rows assert the full pagination contract:

```java
@ParameterizedTest
@CsvSource({
    "1, 15, 2, 1, true,  false, true,  false",
    "2, 15, 2, 2, false, true,  false, true"
})
void shouldGetBookmarksByPage(int page, long totalElements, int totalPages,
        int currentPage, boolean isFirst, boolean isLast,
        boolean hasNext, boolean hasPrevious) throws Exception {
    mockMvc.perform(get("/api/bookmarks?page=" + page))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.totalElements", equalTo((int) totalElements)))
        .andExpect(jsonPath("$.currentPage", equalTo(currentPage)))
        .andExpect(jsonPath("$.isFirst", equalTo(isFirst)))
        .andExpect(jsonPath("$.isLast", equalTo(isLast)));
}
```

The class also covers title search (`shouldSearchBookmarksByTitle`), successful creation (`shouldCreateBookmarkSuccessfully` → 201), and validation failure (`shouldReturnBadRequestWhenUrlIsMissing` → 400).

## Running

Docker must be running. Then:

```bash
cd bookmarker-api
./mvnw test
# or the full lifecycle used by CI:
./mvnw verify
```

Next: [Part 07 — Dockerizing Spring Boot](Part-07-Dockerizing-SpringBoot.md).
