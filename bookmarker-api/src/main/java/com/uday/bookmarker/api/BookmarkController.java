package com.uday.bookmarker.api;

import com.uday.bookmarker.domain.BookmarkDto;
import com.uday.bookmarker.domain.BookmarkService;
import com.uday.bookmarker.domain.BookmarksResponse;
import com.uday.bookmarker.domain.CreateBookmarkRequest;
import com.uday.bookmarker.domain.UpdateBookmarkRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bookmarks")
@Tag(name = "Bookmarks", description = "Bookmark management APIs")
public class BookmarkController {

    private final BookmarkService bookmarkService;

    public BookmarkController(BookmarkService bookmarkService) {
        this.bookmarkService = bookmarkService;
    }

    @GetMapping
    @Operation(summary = "Get or search bookmarks with pagination")
    public BookmarksResponse getBookmarks(
            @RequestParam(defaultValue = "") String query,
            @RequestParam(defaultValue = "1") int page
    ) {
        if (query.isBlank()) {
            return bookmarkService.getBookmarks(page);
        }
        return bookmarkService.searchBookmarks(query, page);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a single bookmark by id")
    public BookmarkDto getBookmarkById(@PathVariable Long id) {
        return bookmarkService.getBookmarkById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new bookmark")
    public BookmarkDto createBookmark(@Valid @RequestBody CreateBookmarkRequest request) {
        return bookmarkService.createBookmark(request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing bookmark")
    public BookmarkDto updateBookmark(
            @PathVariable Long id,
            @Valid @RequestBody UpdateBookmarkRequest request
    ) {
        return bookmarkService.updateBookmark(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a bookmark by id")
    public void deleteBookmark(@PathVariable Long id) {
        bookmarkService.deleteBookmark(id);
    }
}
