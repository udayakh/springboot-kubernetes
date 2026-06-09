import { GetServerSideProps } from 'next'
import SearchForm from '../../components/SearchForm'
import Bookmarks from '../../components/Bookmarks'
import { fetchBookmarks, searchBookmarks } from '../../services/api'
import { BookmarksResponse } from '../../services/models'

interface Props {
  bookmarks: BookmarksResponse
  query: string
}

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
