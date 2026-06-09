import axios from 'axios'
import getConfig from 'next/config'
import { BookmarksResponse, CreateBookmarkRequest } from './models'

function getApiBaseUrl(): string {
  const { serverRuntimeConfig = {}, publicRuntimeConfig = {} } = getConfig() ?? {}
  return serverRuntimeConfig.apiBaseUrl || publicRuntimeConfig.apiBaseUrl || 'http://localhost:8080'
}

function getPublicApiBaseUrl(): string {
  const { publicRuntimeConfig = {} } = getConfig() ?? {}
  return publicRuntimeConfig.apiBaseUrl || 'http://localhost:8080'
}

export async function fetchBookmarks(page = 1): Promise<BookmarksResponse> {
  const url = `${getApiBaseUrl()}/api/bookmarks?page=${page}`
  const response = await axios.get<BookmarksResponse>(url)
  return response.data
}

export async function searchBookmarks(query: string, page = 1): Promise<BookmarksResponse> {
  const url = `${getApiBaseUrl()}/api/bookmarks?query=${encodeURIComponent(query)}&page=${page}`
  const response = await axios.get<BookmarksResponse>(url)
  return response.data
}

export async function createBookmark(request: CreateBookmarkRequest): Promise<void> {
  await axios.post(`${getPublicApiBaseUrl()}/api/bookmarks`, request)
}
