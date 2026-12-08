import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// All /api calls are forwarded to Spring Boot, so the browser sees one origin
// (no CORS needed) and the session cookie is sent automatically.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
})
