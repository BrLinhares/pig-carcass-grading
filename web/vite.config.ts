import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// In development the API runs on localhost:8080; /api is proxied so the browser sees one origin.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': process.env.VITE_API_PROXY ?? 'http://localhost:8080',
    },
  },
})
