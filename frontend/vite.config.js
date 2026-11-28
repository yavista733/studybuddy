import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// En local, /api se reenvía al backend de Spring Boot.
// En AWS, CloudFront hace lo mismo con el comportamiento /api/* hacia el balanceador.
export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
})
