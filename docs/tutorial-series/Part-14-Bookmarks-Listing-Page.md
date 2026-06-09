# Part 14 — Bookmarks Listing Page

We build the main page: a server-rendered list of bookmarks with pagination.

## The Navbar

[components/Navbar.tsx](../../bookmarker-ui-nextjs/components/Navbar.tsx) is a fixed-top Bootstrap navbar with brand and an "Add Bookmark" link:

```tsx
export default function Navbar() {
  return (
    <nav className="navbar navbar-expand-lg navbar-dark bg-dark fixed-top">
      <div className="container">
        <Link className="navbar-brand" href="/bookmarks">Bookmarker</Link>
        <div className="navbar-nav ms-auto">
          <Link className="nav-link" href="/bookmarks/add">Add Bookmark</Link>
        </div>
      </div>
    </nav>
  )
}
```

## The page with SSR

[pages/bookmarks/index.tsx](../../bookmarker-ui-nextjs/pages/bookmarks/index.tsx) fetches data on the server in `getServerSideProps`, choosing list vs. search based on the `query` param, then passes the result as props:

```tsx
export default function BookmarksPage({ bookmarks, query }: Props) {
  return (
    <>
      <SearchForm />
      <Bookmarks bookmarks={bookmarks} query={query} />
    </>
  )
}

export const getServerSideProps: GetServerSideProps = async ({ query: queryParams }) => {
  const page = parseInt(queryParams.page as string || '1', 10)
  const query = (queryParams.query as string) || ''
  const bookmarks = query
    ? await searchBookmarks(query, page)
    : await fetchBookmarks(page)
  return { props: { bookmarks, query } }
}
```

Because the fetch happens server-side, the browser receives fully-rendered HTML — no loading spinner, good for SEO.

## A single bookmark card

[components/Bookmark.tsx](../../bookmarker-ui-nextjs/components/Bookmark.tsx) renders one bookmark as a Bootstrap alert with a title that links out (new tab, `rel="noopener noreferrer"`):

```tsx
export default function Bookmark({ bookmark }: Props) {
  return (
    <div className="alert alert-primary" role="alert">
      <h5>
        <Link href={bookmark.url} target="_blank" rel="noopener noreferrer"
              className="text-decoration-none">
          {bookmark.title}
        </Link>
      </h5>
    </div>
  )
}
```

## The list container

[components/Bookmarks.tsx](../../bookmarker-ui-nextjs/components/Bookmarks.tsx) maps the data array to cards and appends pagination. The `key={bookmark.id}` gives React stable identity:

```tsx
export default function Bookmarks({ bookmarks, query }: Props) {
  return (
    <>
      {bookmarks.data.map((bookmark) => (
        <BookmarkCard key={bookmark.id} bookmark={bookmark} />
      ))}
      <Pagination bookmarks={bookmarks} query={query} />
    </>
  )
}
```

## Pagination controls

[components/Pagination.tsx](../../bookmarker-ui-nextjs/components/Pagination.tsx) renders First / Previous / Next / Last, disabling ends based on `isFirst`/`isLast` and preserving the active `query`:

```tsx
function buildHref(page: number, query?: string): string {
  const base = `/bookmarks?page=${page}`
  return query ? `${base}&query=${encodeURIComponent(query)}` : base
}
// First & Previous disabled when isFirst; Next & Last disabled when isLast
```

The page-number metadata it consumes (`currentPage`, `totalPages`, `isFirst`, `isLast`) comes straight from the backend's `BookmarksResponse`.

Next: [Part 15 — Search Feature UI](Part-15-Search-Feature-UI.md).
