import Link from 'next/link'
import { Bookmark as BookmarkModel } from '../services/models'

interface Props {
  bookmark: BookmarkModel
}

export default function Bookmark({ bookmark }: Props) {
  return (
    <div className="alert alert-primary" role="alert">
      <h5>
        <Link
          href={bookmark.url}
          target="_blank"
          rel="noopener noreferrer"
          className="text-decoration-none"
        >
          {bookmark.title}
        </Link>
      </h5>
    </div>
  )
}
