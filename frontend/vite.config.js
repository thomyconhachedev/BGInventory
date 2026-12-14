import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// El proxy evita problemas de CORS/preflight con el API Gateway (Spring Cloud Gateway, puerto 8080).
// Todas las peticiones /api/** se reenvían al gateway en tiempo de desarrollo.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
});
