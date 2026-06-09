import Link from 'next/link'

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
