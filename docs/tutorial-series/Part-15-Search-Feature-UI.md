# Part 15 — Search Feature UI

We wire the search box to the backend search endpoint from [Part 09](Part-09-Search-Bookmarks-API.md). The approach uses **URL-driven state**: searching navigates to a URL with a `query` param, and the page's `getServerSideProps` re-fetches.

## The search form

[components/SearchForm.tsx](../../bookmarker-ui-nextjs/components/SearchForm.tsx) is a controlled input. On submit it pushes a new route — empty input returns to the plain list:

```tsx
import { useRouter } from 'next/router'
import { FormEvent, useState } from 'react'

export default function SearchForm() {
  const router = useRouter()
  const [query, setQuery] = useState('')

  function handleSearch(e: FormEvent<HTMLFormElement>) {
    e.preventDefault()
    if (!query.trim()) {
      router.push('/bookmarks')
    } else {
      router.push(`/bookmarks?page=1&query=${encodeURIComponent(query)}`)
    }
  }

  return (
    <form className="d-flex my-3" onSubmit={handleSearch}>
      <input type="text" className="form-control me-2"
             placeholder="Search by title..."
             value={query} onChange={(e) => setQuery(e.target.value)} />
      <button type="submit" className="btn btn-outline-primary">Search</button>
    </form>
  )
}
```

## Why route-based search

Instead of holding results in component state and calling the API from the browser, submitting navigates to `/bookmarks?query=...&page=1`. That triggers `getServerSideProps` in [pages/bookmarks/index.tsx](../../bookmarker-ui-nextjs/pages/bookmarks/index.tsx), which calls `searchBookmarks(...)`. Benefits:

- **Shareable/bookmarkable** search URLs.
- **Back/forward** browser navigation works.
- Search results are **server-rendered** like the rest of the page.
- The same SSR path handles both list and search — no duplicate fetching logic in the browser.

## Pagination stays in sync

Searching always resets to `page=1`. The `Pagination` component's `buildHref` carries the `query` forward, so paging through search results keeps the term:

```tsx
const base = `/bookmarks?page=${page}`
return query ? `${base}&query=${encodeURIComponent(query)}` : base
```

## Try it

With the API and UI running:

1. Type `spring` and submit → URL becomes `/bookmarks?page=1&query=spring`.
2. The server fetches matching bookmarks and renders them.
3. Clear the box and submit → back to `/bookmarks`.

Next: [Part 16 — Add Bookmark Feature](Part-16-Add-Bookmark-Feature.md).
