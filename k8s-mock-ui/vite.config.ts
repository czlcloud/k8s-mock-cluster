import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': 'http://localhost:6443',
      '/apis': 'http://localhost:6443',
      '/clusters': 'http://localhost:6443',
      '/healthz': 'http://localhost:6443',
      '/version': 'http://localhost:6443',
    },
  },
})
