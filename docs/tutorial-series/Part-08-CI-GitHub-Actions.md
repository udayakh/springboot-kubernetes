# Part 08 — CI with GitHub Actions

We automate build, test, and image publishing with GitHub Actions. The workflow is [.github/workflows/build.yml](../../.github/workflows/build.yml).

## Trigger

It runs on a push to **any** branch:

```yaml
on:
  push:
    branches: ["**"]
```

Tests run on every branch; Docker images are published **only from `main`**.

## The `build-api` job

```yaml
build-api:
  runs-on: ubuntu-latest
  defaults:
    run:
      working-directory: bookmarker-api
  steps:
    - uses: actions/checkout@v4
    - name: Set up JDK 21
      uses: actions/setup-java@v4
      with:
        java-version: '21'
        distribution: 'temurin'
        cache: maven
    - name: Run tests
      run: ./mvnw verify
    - name: Build and push Docker image
      if: github.ref == 'refs/heads/main'
      run: |
        ./mvnw clean package -DskipTests
        echo "${{ secrets.DOCKER_PASSWORD }}" | docker login -u "${{ secrets.DOCKER_USERNAME }}" --password-stdin
        ./mvnw spring-boot:build-image -DskipTests
```

`./mvnw verify` compiles and runs the Testcontainers suite — GitHub's `ubuntu-latest` runners have Docker available, so the PostgreSQL container starts just like locally. Image publishing uses Buildpacks ([Part 07](Part-07-Dockerizing-SpringBoot.md)).

## The `build-ui` job

```yaml
build-ui:
  runs-on: ubuntu-latest
  defaults:
    run:
      working-directory: bookmarker-ui-nextjs
  steps:
    - uses: actions/checkout@v4
    - name: Set up Node.js
      uses: actions/setup-node@v4
      with:
        node-version: '20'
        cache: npm
    - name: Install dependencies
      run: npm ci
    - name: Build application
      run: npm run build
    - name: Build and push Docker image
      if: github.ref == 'refs/heads/main'
      run: |
        echo "${{ secrets.DOCKER_PASSWORD }}" | docker login -u "${{ secrets.DOCKER_USERNAME }}" --password-stdin
        docker build -t udaykumar/bookmarker-ui-nextjs:latest .
        docker push udaykumar/bookmarker-ui-nextjs:latest
```

`npm ci` installs exactly what's in the lockfile (reproducible), and `npm run build` fails the job on any TypeScript or build error.

## Required secrets

In **Settings → Secrets and variables → Actions**, add:

| Secret | Value |
|---|---|
| `DOCKER_USERNAME` | Docker Hub username |
| `DOCKER_PASSWORD` | Docker Hub access token |

## Triggering

```bash
git push origin feature/my-branch   # runs tests only
git push origin main                # tests + publishes both images
```

Next: [Part 09 — Search Bookmarks API](Part-09-Search-Bookmarks-API.md).
