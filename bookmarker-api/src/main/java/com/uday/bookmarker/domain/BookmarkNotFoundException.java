package com.uday.bookmarker.domain;

public class BookmarkNotFoundException extends RuntimeException {

    public BookmarkNotFoundException(Long id) {
        super("Bookmark with id " + id + " was not found");
    }
}
