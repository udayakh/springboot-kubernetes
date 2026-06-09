# Part 16 — Add Bookmark Feature

We add a form to create bookmarks, calling `POST /api/bookmarks` from [Part 10](Part-10-Create-Bookmarks-API.md). Unlike the list page, this is a **client-side** interaction.

## The add page

Create `pages/bookmarks/add.tsx`. The "Add Bookmark" link in [Navbar.tsx](../../bookmarker-ui-nextjs/components/Navbar.tsx) already points at `/bookmarks/add`. It is a controlled form that posts via the API client and redirects back to the list on success:

```tsx
import { useRouter } from 'next/router'
import { FormEvent, useState } from 'react'
import { createBookmark } from '../../services/api'

export default function AddBookmarkPage() {
  const router = useRouter()
  const [title, setTitle] = useState('')
  const [url, setUrl] = useState('')
  const [error, setError] = useState('')

  async function handleSubmit(e: FormEvent<HTMLFormElement>) {
    e.preventDefault()
    setError('')
    try {
      await createBookmark({ title, url })
      router.push('/bookmarks')
    } catch {
      setError('Failed to create bookmark. Please check the fields and try again.')
    }
  }

  return (
    <div className="my-4">
      <h3>Add Bookmark</h3>
      {error && <div className="alert alert-danger">{error}</div>}
      <form onSubmit={handleSubmit}>
        <div className="mb-3">
          <label className="form-label">Title</label>
          <input className="form-control" value={title}
                 onChange={(e) => setTitle(e.target.value)} required />
        </div>
        <div className="mb-3">
          <label className="form-label">URL</label>
          <input className="form-control" type="url" value={url}
                 onChange={(e) => setUrl(e.target.value)} required />
        </div>
        <button type="submit" className="btn btn-primary">Save</button>
      </form>
    </div>
  )
}
```

## Client-side vs. server-side

The list page fetches in `getServerSideProps` (server). This add form runs entirely in the browser — `createBookmark` is invoked from an event handler. Both go through [services/api.ts](../../bookmarker-ui-nextjs/services/api.ts), which builds the request to the Spring Boot API.

> Because this POST originates in the browser, it relies on the **public** API base URL and on CORS being open on the backend — see [WebMvcConfig.java](../../bookmarker-api/src/main/java/com/uday/bookmarker/config/WebMvcConfig.java), which allows `/api/**` from any origin. The host/container URL split is covered in [Part 17](Part-17-Host-Container-Communication.md).

## Validation, two layers

- **Client**: the `required` attributes and `type="url"` give instant feedback.
- **Server**: `@NotEmpty` on [CreateBookmarkRequest](../../bookmarker-api/src/main/java/com/uday/bookmarker/domain/CreateBookmarkRequest.java) returns `400` for bad payloads, which the `catch` surfaces as an error message.

After a successful save, `router.push('/bookmarks')` returns to the list, where SSR shows the new bookmark at the top (sorted by `createdAt DESC`).

Next: [Part 17 — Host ↔ Container Communication](Part-17-Host-Container-Communication.md).
