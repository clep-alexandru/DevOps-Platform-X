import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      '/api': {
        target: 'http://localhost:8080', // backend
        changeOrigin: true,
        // optional daca backend-ul deja are prefix /api si vrei sa il elimini/adaugi:
        // rewrite: path => path.replace(/^\/api/, ''),
      },
    },
  },
})
