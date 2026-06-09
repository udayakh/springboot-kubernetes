# Part 12 — Intro to React & Next.js

We now switch to the frontend, [bookmarker-ui-nextjs/](../../bookmarker-ui-nextjs/). Before writing code, a quick orientation.

## Why Next.js

React on its own is a view library — you assemble routing, data-fetching, and a build pipeline yourself. **Next.js** is a React *framework* that supplies:

- **File-based routing** — a file under `pages/` becomes a route.
- **Server-Side Rendering (SSR)** — pages can fetch data on the server and send fully-rendered HTML, which is great for SEO and first-paint.
- **A zero-config build** — `next dev`, `next build`, `next start`.

This project uses the **Pages Router** (the `pages/` directory), with SSR via `getServerSideProps`.

## SSR vs. client-side fetching — why it matters here

The bookmark list is fetched with `getServerSideProps`, which runs **on the Node server**, not in the browser. That has a concrete consequence for deployment: the server and the browser may reach the API at *different* URLs. We solve this with two runtime configs (`serverRuntimeConfig` / `publicRuntimeConfig`) — see [Part 17](Part-17-Host-Container-Communication.md).

## Dependencies

From [package.json](../../bookmarker-ui-nextjs/package.json):

```json
{
  "dependencies": {
    "axios": "^1.7.9",
    "bootstrap": "^5.3.3",
    "next": "15.0.3",
    "react": "^19.0.0",
    "react-dom": "^19.0.0"
  },
  "devDependencies": {
    "@types/node": "^22.10.5",
    "@types/react": "^19.0.2",
    "@types/react-dom": "^19.0.2",
    "typescript": "^5.7.3"
  }
}
```

- **axios** — HTTP client for calling the Spring Boot API.
- **bootstrap** — styling (imported globally, see [Part 13](Part-13-NextJS-Project-Setup.md)).
- **TypeScript** — type-safe components and API models.

## TypeScript config

[tsconfig.json](../../bookmarker-ui-nextjs/tsconfig.json) is the Next.js default with `strict: true`, the `@/*` path alias mapping to the project root, and `jsx: "preserve"` (Next handles JSX transformation).

## Component model

We'll build small, focused components:

| Component | Role |
|---|---|
| `Navbar` | top navigation bar |
| `SearchForm` | search input |
| `Bookmark` | a single bookmark card |
| `Bookmarks` | list of cards + pagination |
| `Pagination` | First/Prev/Next/Last controls |

Next: [Part 13 — Next.js Project Setup](Part-13-NextJS-Project-Setup.md).
