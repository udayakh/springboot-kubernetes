package com.uday.bookmarker.api;

import com.uday.bookmarker.domain.Bookmark;
import com.uday.bookmarker.domain.BookmarkRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.stream.IntStream;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:tc:postgresql:16-alpine:///appdb"
})
class BookmarkControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    BookmarkRepository bookmarkRepository;

    @BeforeEach
    void setUp() {
        bookmarkRepository.deleteAllInBatch();

        List<Bookmark> bookmarks = IntStream.rangeClosed(1, 15)
            .mapToObj(i -> new Bookmark("Bookmark Title " + i, "https://www.bookmark" + i + ".com"))
            .toList();

        bookmarkRepository.saveAll(bookmarks);
    }

    @ParameterizedTest
    @CsvSource({
        "1, 15, 2, 1, true,  false, true,  false",
        "2, 15, 2, 2, false, true,  false, true"
    })
    void shouldGetBookmarksByPage(
            int page,
            long totalElements, int totalPages, int currentPage,
            boolean isFirst, boolean isLast, boolean hasNext, boolean hasPrevious
    ) throws Exception {
        mockMvc.perform(get("/api/bookmarks?page=" + page))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements", equalTo((int) totalElements)))
            .andExpect(jsonPath("$.totalPages", equalTo(totalPages)))
            .andExpect(jsonPath("$.currentPage", equalTo(currentPage)))
            .andExpect(jsonPath("$.isFirst", equalTo(isFirst)))
            .andExpect(jsonPath("$.isLast", equalTo(isLast)))
            .andExpect(jsonPath("$.hasNext", equalTo(hasNext)))
            .andExpect(jsonPath("$.hasPrevious", equalTo(hasPrevious)));
    }

    @ParameterizedTest
    @CsvSource({
        "Title 1, 7",
        "Title 9, 1"
    })
    void shouldSearchBookmarksByTitle(String query, int expectedCount) throws Exception {
        mockMvc.perform(get("/api/bookmarks?query=" + query))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements", equalTo(expectedCount)));
    }

    @Test
    void shouldCreateBookmarkSuccessfully() throws Exception {
        mockMvc.perform(
            post("/api/bookmarks")
                .contentType("application/json")
                .content("""
                    {"title": "Uday Blog", "url": "https://uday.in"}
                    """)
        )
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").isNotEmpty())
        .andExpect(jsonPath("$.title", equalTo("Uday Blog")))
        .andExpect(jsonPath("$.url", equalTo("https://uday.in")));
    }

    @Test
    void shouldReturnBadRequestWhenUrlIsMissing() throws Exception {
        mockMvc.perform(
            post("/api/bookmarks")
                .contentType("application/json")
                .content("""
                    {"title": "Uday Blog"}
                    """)
        )
        .andExpect(status().isBadRequest());
    }

    @Test
    void shouldGetBookmarkById() throws Exception {
        Long id = bookmarkRepository.findAll().getFirst().getId();

        mockMvc.perform(get("/api/bookmarks/" + id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id", equalTo(id.intValue())))
            .andExpect(jsonPath("$.title").isNotEmpty())
            .andExpect(jsonPath("$.url").isNotEmpty());
    }

    @Test
    void shouldReturnNotFoundWhenBookmarkDoesNotExist() throws Exception {
        mockMvc.perform(get("/api/bookmarks/99999"))
            .andExpect(status().isNotFound());
    }

    @Test
    void shouldUpdateBookmarkSuccessfully() throws Exception {
        Long id = bookmarkRepository.findAll().getFirst().getId();

        mockMvc.perform(
            put("/api/bookmarks/" + id)
                .contentType("application/json")
                .content("""
                    {"title": "Updated Title", "url": "https://updated.example.com"}
                    """)
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id", equalTo(id.intValue())))
        .andExpect(jsonPath("$.title", equalTo("Updated Title")))
        .andExpect(jsonPath("$.url", equalTo("https://updated.example.com")));
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingMissingBookmark() throws Exception {
        mockMvc.perform(
            put("/api/bookmarks/99999")
                .contentType("application/json")
                .content("""
                    {"title": "Updated Title", "url": "https://updated.example.com"}
                    """)
        )
        .andExpect(status().isNotFound());
    }

    @Test
    void shouldDeleteBookmarkSuccessfully() throws Exception {
        Long id = bookmarkRepository.findAll().getFirst().getId();

        mockMvc.perform(delete("/api/bookmarks/" + id))
            .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/bookmarks/" + id))
            .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnNotFoundWhenDeletingMissingBookmark() throws Exception {
        mockMvc.perform(delete("/api/bookmarks/99999"))
            .andExpect(status().isNotFound());
    }
}
