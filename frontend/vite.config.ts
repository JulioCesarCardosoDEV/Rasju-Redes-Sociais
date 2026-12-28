import react from '@vitejs/plugin-react'
import { fileURLToPath, URL } from 'node:url'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  devtools: {
    // Remove this `apply` property to enable devtools for build as well
    apply: 'serve',
  },
  plugins: [react()],
  resolve: {
    alias: {
      // "@/compartilhado/interface" -> "src/compartilhado/interface"
      '@': fileURLToPath(new URL('./src', import.meta.url)),
    },
  },
  server: {
    proxy: {
      // Em desenvolvimento, "/linkedin/..." e "/api/..." vão para o backend, evitando CORS
      '/linkedin': 'http://localhost:8080',
      '/api': 'http://localhost:8080',
    },
  },
})
