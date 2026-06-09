/** @type {import('next').NextConfig} */
const nextConfig = {
  async redirects() {
    return [
      {
        source: '/',
        destination: '/bookmarks',
        permanent: false,
      },
    ]
  },
  serverRuntimeConfig: {
    apiBaseUrl: process.env.SERVER_SIDE_API_BASE_URL || 'http://localhost:8080',
  },
  publicRuntimeConfig: {
    apiBaseUrl: process.env.NEXT_PUBLIC_API_BASE_URL || 'http://localhost:8080',
  },
}

module.exports = nextConfig
