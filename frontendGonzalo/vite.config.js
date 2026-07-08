import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// Single-port dev server. Todas las llamadas del front van a /api (mismo origen) y Vite las
// reenvía al gateway del backend → un solo puerto en el navegador y sin CORS.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: process.env.VITE_GATEWAY_URL || 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
})
