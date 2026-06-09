package com.uday.bookmarker.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.domain.Page;
import java.util.List;

public record BookmarksResponse(
        List<BookmarkDto> data,
        long totalElements,
        int totalPages,
        int currentPage,
        @JsonProperty("isFirst") boolean isFirst,
        @JsonProperty("isLast") boolean isLast,
        boolean hasNext,
        boolean hasPrevious
) {
    public static BookmarksResponse from(Page<BookmarkDto> page) {
        return new BookmarksResponse(
            page.getContent(),
            page.getTotalElements(),
            page.getTotalPages(),
            page.getNumber() + 1,
            page.isFirst(),
            page.isLast(),
            page.hasNext(),
            page.hasPrevious()
        );
    }
}
