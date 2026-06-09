package com.uday.bookmarker.domain;

import java.time.Instant;

public record BookmarkDto(Long id, String title, String url, Instant createdAt) {

    static BookmarkDto from(Bookmark bookmark) {
        return new BookmarkDto(
            bookmark.getId(),
            bookmark.getTitle(),
            bookmark.getUrl(),
            bookmark.getCreatedAt()
        );
    }
}
