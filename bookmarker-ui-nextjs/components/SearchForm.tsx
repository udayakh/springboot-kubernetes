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
      <input
        type="text"
        className="form-control me-2"
        placeholder="Search by title..."
        value={query}
        onChange={(e) => setQuery(e.target.value)}
      />
      <button type="submit" className="btn btn-outline-primary">Search</button>
    </form>
  )
}
