import { FormEvent, useState } from 'react'
import { useRouter } from 'next/router'
import { GetServerSideProps } from 'next'
import { createBookmark } from '../../services/api'

export default function AddBookmarkPage() {
  const router = useRouter()
  const [title, setTitle] = useState('')
  const [url, setUrl] = useState('')
  const [error, setError] = useState('')

  async function handleSubmit(e: FormEvent<HTMLFormElement>) {
    e.preventDefault()
    if (!url.trim()) {
      setError('URL is required')
      return
    }
    try {
      await createBookmark({ title, url })
      await router.push('/bookmarks')
    } catch {
      setError('Failed to save bookmark. Please try again.')
    }
  }

  return (
    <div className="card mt-3">
      <div className="card-header">Add New Bookmark</div>
      <div className="card-body">
        {error && <div className="alert alert-danger">{error}</div>}
        <form onSubmit={handleSubmit}>
          <div className="mb-3">
            <label htmlFor="url" className="form-label">URL *</label>
            <input
              id="url"
              type="url"
              className="form-control"
              value={url}
              onChange={(e) => setUrl(e.target.value)}
              required
            />
          </div>
          <div className="mb-3">
            <label htmlFor="title" className="form-label">Title</label>
            <input
              id="title"
              type="text"
              className="form-control"
              value={title}
              onChange={(e) => setTitle(e.target.value)}
            />
          </div>
          <button type="submit" className="btn btn-primary">Save Bookmark</button>
        </form>
      </div>
    </div>
  )
}

export const getServerSideProps: GetServerSideProps = async () => {
  return { props: {} }
}
