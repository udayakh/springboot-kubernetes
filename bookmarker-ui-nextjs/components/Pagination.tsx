import Link from 'next/link'
import { BookmarksResponse } from '../services/models'

interface Props {
  bookmarks: BookmarksResponse
  query?: string
}

function buildHref(page: number, query?: string): string {
  const base = `/bookmarks?page=${page}`
  return query ? `${base}&query=${encodeURIComponent(query)}` : base
}

export default function Pagination({ bookmarks, query }: Props) {
  const { currentPage, totalPages, isFirst, isLast } = bookmarks

  return (
    <nav aria-label="Bookmark pagination" className="mt-3">
      <ul className="pagination justify-content-center">
        <li className={`page-item ${isFirst ? 'disabled' : ''}`}>
          <Link className="page-link" href={buildHref(1, query)}>First</Link>
        </li>
        <li className={`page-item ${isFirst ? 'disabled' : ''}`}>
          <Link className="page-link" href={buildHref(currentPage - 1, query)}>Previous</Link>
        </li>
        <li className={`page-item ${isLast ? 'disabled' : ''}`}>
          <Link className="page-link" href={buildHref(currentPage + 1, query)}>Next</Link>
        </li>
        <li className={`page-item ${isLast ? 'disabled' : ''}`}>
          <Link className="page-link" href={buildHref(totalPages, query)}>Last</Link>
        </li>
      </ul>
    </nav>
  )
}
