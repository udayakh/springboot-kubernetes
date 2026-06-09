CREATE SEQUENCE bookmark_id_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE bookmarks (
    id         BIGINT        NOT NULL DEFAULT nextval('bookmark_id_seq'),
    title      VARCHAR(255)  NOT NULL,
    url        VARCHAR(1024) NOT NULL,
    created_at TIMESTAMP,
    PRIMARY KEY (id)
);
