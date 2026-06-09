# Part 13 — Next.js Project Setup

We scaffold the frontend and establish the app shell, models, and API client.

## Create the project

```bash
npx create-next-app@latest bookmarker-ui-nextjs --typescript
cd bookmarker-ui-nextjs
npm install axios bootstrap
```

The scripts in [package.json](../../bookmarker-ui-nextjs/package.json) are the Next.js standard set: `dev`, `build`, `start`, `lint`.

## The app shell

[pages/_app.tsx](../../bookmarker-ui-nextjs/pages/_app.tsx) wraps every page. It imports Bootstrap globally, renders the shared `Navbar`, and centers content in a Bootstrap container:

```tsx
import type { AppProps } from 'next/app'
import Navbar from '../components/Navbar'
import '../styles/globals.css'
import 'bootstrap/dist/css/bootstrap.min.css'

export default function App({ Component, pageProps }: AppProps) {
  return (
    <>
      <Navbar />
      <main className="container">
        <Component {...pageProps} />
      </main>
    </>
  )
}
```

## Root redirect

[next.config.js](../../bookmarker-ui-nextjs/next.config.js) redirects `/` to `/bookmarks` and declares the two API base URLs (covered fully in [Part 17](Part-17-Host-Container-Communication.md)):

```js
const nextConfig = {
  async redirects() {
    return [{ source: '/', destination: '/bookmarks', permanent: false }]
  },
  serverRuntimeConfig: {
    apiBaseUrl: process.env.SERVER_SIDE_API_BASE_URL || 'http://localhost:8080',
  },
  publicRuntimeConfig: {
    apiBaseUrl: process.env.NEXT_PUBLIC_API_BASE_URL || 'http://localhost:8080',
  },
}
module.exports = nextConfig
```

## Typed API models

[services/models.ts](../../bookmarker-ui-nextjs/services/models.ts) mirrors the backend's JSON contract from [Part 05](Part-05-DTO-Projections.md):

```ts
export interface Bookmark {
  id: number; title: string; url: string; createdAt: string
}

export interface BookmarksResponse {
  data: Bookmark[]
  totalElements: number; totalPages: number; currentPage: number
  isFirst: boolean; isLast: boolean; hasNext: boolean; hasPrevious: boolean
}

export interface CreateBookmarkRequest { title: string; url: string }
```

## The API client

`services/api.ts` wraps Axios calls. Because data is fetched on the server via `getServerSideProps`, it reads the **server-side** base URL through `getConfig()`:

```ts
import axios from 'axios'
import getConfig from 'next/config'
import { BookmarksResponse, CreateBookmarkRequest } from './models'

const { serverRuntimeConfig } = getConfig()
const baseURL = serverRuntimeConfig.apiBaseUrl

export async function fetchBookmarks(page = 1): Promise<BookmarksResponse> {
  const res = await axios.get(`${baseURL}/api/bookmarks?page=${page}`)
  return res.data
}

export async function searchBookmarks(query: string, page = 1): Promise<BookmarksResponse> {
  const res = await axios.get(`${baseURL}/api/bookmarks?query=${encodeURIComponent(query)}&page=${page}`)
  return res.data
}

export async function createBookmark(req: CreateBookmarkRequest): Promise<void> {
  await axios.post(`${baseURL}/api/bookmarks`, req)
}
```

## Run it

```bash
npm run dev   # http://localhost:3000  -> redirects to /bookmarks
```

Next: [Part 14 — Bookmarks Listing Page](Part-14-Bookmarks-Listing-Page.md).
