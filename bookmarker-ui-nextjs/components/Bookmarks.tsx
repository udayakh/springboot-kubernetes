import BookmarkCard from './Bookmark'
import Pagination from './Pagination'
import { BookmarksResponse } from '../services/models'

interface Props {
  bookmarks: BookmarksResponse
  query?: string
}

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
