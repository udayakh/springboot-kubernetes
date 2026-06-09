package com.uday.bookmarker.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class BookmarkService {

    private static final int PAGE_SIZE = 10;

    private final BookmarkRepository bookmarkRepository;

    public BookmarkService(BookmarkRepository bookmarkRepository) {
        this.bookmarkRepository = bookmarkRepository;
    }

    @Transactional(readOnly = true)
    public BookmarksResponse getBookmarks(int pageNo) {
        Pageable pageable = buildPageable(pageNo);
        Page<BookmarkDto> page = bookmarkRepository.findBookmarks(pageable);
        return BookmarksResponse.from(page);
    }

    @Transactional(readOnly = true)
    public BookmarksResponse searchBookmarks(String query, int pageNo) {
        Pageable pageable = buildPageable(pageNo);
        Page<BookmarkDto> page = bookmarkRepository.searchBookmarks(query, pageable);
        return BookmarksResponse.from(page);
    }

    @Transactional(readOnly = true)
    public BookmarkDto getBookmarkById(Long id) {
        Bookmark bookmark = bookmarkRepository.findById(id)
            .orElseThrow(() -> new BookmarkNotFoundException(id));
        return BookmarkDto.from(bookmark);
    }

    public BookmarkDto createBookmark(CreateBookmarkRequest request) {
        Bookmark bookmark = new Bookmark(request.title(), request.url());
        Bookmark saved = bookmarkRepository.save(bookmark);
        return BookmarkDto.from(saved);
    }

    public BookmarkDto updateBookmark(Long id, UpdateBookmarkRequest request) {
        Bookmark bookmark = bookmarkRepository.findById(id)
            .orElseThrow(() -> new BookmarkNotFoundException(id));
        bookmark.update(request.title(), request.url());
        return BookmarkDto.from(bookmark);
    }

    public void deleteBookmark(Long id) {
        if (!bookmarkRepository.existsById(id)) {
            throw new BookmarkNotFoundException(id);
        }
        bookmarkRepository.deleteById(id);
    }

    private Pageable buildPageable(int pageNo) {
        int page = Math.max(0, pageNo - 1);
        return PageRequest.of(page, PAGE_SIZE, Sort.by(Sort.Direction.DESC, "createdAt"));
    }
}
