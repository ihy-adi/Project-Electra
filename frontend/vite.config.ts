import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  server: {
    // Send API calls to Spring Boot, so the browser sees one address.
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
})
