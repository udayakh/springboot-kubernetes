# Part 02 — Project Setup

We bootstrap the Spring Boot API module that lives under [bookmarker-api/](../../bookmarker-api/).

## Generating the project

Use [start.spring.io](https://start.spring.io) with:

- **Project**: Maven, **Language**: Java, **Spring Boot**: 4.0.0
- **Group**: `com.uday`, **Artifact**: `bookmarker-api`, **Java**: 21
- **Dependencies**: Spring Web, Spring Data JPA, Validation, Actuator, Flyway Migration, PostgreSQL Driver, H2 Database, Spring Boot DevTools

## The `pom.xml`

The key pieces of [bookmarker-api/pom.xml](../../bookmarker-api/pom.xml):

```xml
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>4.0.0</version>
</parent>

<properties>
    <java.version>21</java.version>
    <testcontainers.version>1.20.4</testcontainers.version>
    <springdoc.version>2.8.3</springdoc.version>
</properties>
```

Beyond the starters, we add SpringDoc for Swagger UI and Testcontainers (`junit-jupiter` + `postgresql`) for integration tests. Because Spring Boot 4.0.0 milestone artifacts are served from Spring's milestone repository, the POM declares both `<repositories>` and `<pluginRepositories>` pointing at `https://repo.spring.io/milestone`.

The Spring Boot Maven plugin is configured to produce an OCI image named `udaykumar/bookmarker-api` via Cloud-Native Buildpacks:

```xml
<plugin>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-maven-plugin</artifactId>
    <configuration>
        <image><name>udaykumar/bookmarker-api</name></image>
    </configuration>
</plugin>
```

## The application entry point

[BookmarkerApiApplication.java](../../bookmarker-api/src/main/java/com/uday/bookmarker/BookmarkerApiApplication.java) is a standard Spring Boot bootstrap class:

```java
@SpringBootApplication
public class BookmarkerApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(BookmarkerApiApplication.class, args);
    }
}
```

## Base configuration

[application.properties](../../bookmarker-api/src/main/resources/application.properties) holds defaults shared across all profiles:

```properties
spring.application.name=bookmarker-api
server.port=8181
spring.mvc.problemdetails.enabled=true
spring.flyway.locations=classpath:db/migration
spring.threads.virtual.enabled=true

management.endpoints.web.exposure.include=health,info,metrics
management.endpoint.health.show-details=always

springdoc.swagger-ui.path=/swagger-ui.html
```

Notable choices:

- `server.port=8181` — non-default port to avoid clashes.
- `spring.threads.virtual.enabled=true` — Java 21 virtual threads for request handling.
- `spring.mvc.problemdetails.enabled=true` — RFC 7807 problem-detail error responses.
- Actuator exposes only `health`, `info`, `metrics`.

## Running it

```bash
cd bookmarker-api
./mvnw spring-boot:run
```

It will start on port 8181. We will give it a database and endpoints in the next parts.

Next: [Part 03 — Get Bookmarks API](Part-03-GetBookmarks-API.md).
