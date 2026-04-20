import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  define: {
    // sockjs-client uses Node.js `global` — polyfill for browser/Vite
    global: 'globalThis',
  },
})
