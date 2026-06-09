# Part 04 — Flyway Migrations

Rather than letting Hibernate auto-create tables (`ddl-auto`), we manage the schema explicitly with **Flyway**. Migrations are versioned, repeatable, and run automatically at startup.

## How Flyway is wired

The Flyway and database dependencies are in [pom.xml](../../bookmarker-api/pom.xml):

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-flyway</artifactId>
</dependency>
<dependency>
    <groupId>org.flywaydb</groupId>
    <artifactId>flyway-database-postgresql</artifactId>
</dependency>
```

And the location is set in [application.properties](../../bookmarker-api/src/main/resources/application.properties):

```properties
spring.flyway.locations=classpath:db/migration
```

On startup, Flyway scans that classpath folder, compares applied versions against its `flyway_schema_history` table, and runs any pending `V*` scripts in order.

## V1 — schema

[V1__create_bookmarks_table.sql](../../bookmarker-api/src/main/resources/db/migration/V1__create_bookmarks_table.sql) creates the sequence and table. The sequence increments by 50 to match Hibernate's default pooled-sequence allocation, avoiding a round-trip per insert:

```sql
CREATE SEQUENCE bookmark_id_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE bookmarks (
    id         BIGINT        NOT NULL DEFAULT nextval('bookmark_id_seq'),
    title      VARCHAR(255)  NOT NULL,
    url        VARCHAR(1024) NOT NULL,
    created_at TIMESTAMP,
    PRIMARY KEY (id)
);
```

## V2 — seed data

[V2__insert_sample_data.sql](../../bookmarker-api/src/main/resources/db/migration/V2__insert_sample_data.sql) inserts a dozen reference bookmarks so the app has something to show on first run:

```sql
INSERT INTO bookmarks (title, url, created_at) VALUES
('Spring Boot Official Docs', 'https://docs.spring.io/spring-boot/...', CURRENT_TIMESTAMP),
('Kubernetes Official Docs',  'https://kubernetes.io/docs/home/',      CURRENT_TIMESTAMP),
-- ...12 rows total
('Lens IDE for Kubernetes',   'https://k8slens.dev/',                  CURRENT_TIMESTAMP);
```

## Migration naming rules

Flyway parses filenames as `V<version>__<description>.sql`:

- `V` prefix marks a versioned migration.
- The version (`1`, `2`, `2.1`, …) determines order.
- A **double** underscore separates version from description.

Once a migration has run against an environment, **never edit it** — Flyway validates checksums and will fail if a past migration changed. Add a new `V3__...` instead.

## Verifying

After startup you can confirm the history table:

```sql
SELECT version, description, success FROM flyway_schema_history;
```

Next: [Part 05 — DTO Projections](Part-05-DTO-Projections.md).
