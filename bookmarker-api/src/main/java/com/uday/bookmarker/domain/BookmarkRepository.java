package com.uday.bookmarker.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface BookmarkRepository extends JpaRepository<Bookmark, Long> {

    @Query("""
           SELECT new com.uday.bookmarker.domain.BookmarkDto(b.id, b.title, b.url, b.createdAt)
           FROM Bookmark b
           """)
    Page<BookmarkDto> findBookmarks(Pageable pageable);

    @Query("""
           SELECT new com.uday.bookmarker.domain.BookmarkDto(b.id, b.title, b.url, b.createdAt)
           FROM Bookmark b
           WHERE LOWER(b.title) LIKE LOWER(CONCAT('%', :query, '%'))
           """)
    Page<BookmarkDto> searchBookmarks(String query, Pageable pageable);
}
