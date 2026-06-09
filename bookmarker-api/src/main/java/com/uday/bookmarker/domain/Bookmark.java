package com.uday.bookmarker.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "bookmarks")
public class Bookmark {

    @Id
    @SequenceGenerator(name = "bookmark_id_seq_gen", sequenceName = "bookmark_id_seq")
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "bookmark_id_seq_gen")
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String url;

    @Column(name = "created_at")
    private Instant createdAt;

    protected Bookmark() {}

    public Bookmark(String title, String url) {
        this.title = title;
        this.url = url;
        this.createdAt = Instant.now();
    }

    public void update(String title, String url) {
        this.title = title;
        this.url = url;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getUrl() { return url; }
    public Instant getCreatedAt() { return createdAt; }
}
