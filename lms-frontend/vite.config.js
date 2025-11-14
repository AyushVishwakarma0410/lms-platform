import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],

  // --- THIS IS THE NEW SECTION ---
  // We are adding the 'server' configuration object
  server: {
    // Inside 'server', we add the 'proxy' configuration
    proxy: {
      // This rule says: "any request starting with /api..."
      '/api': {
        // "...should be forwarded to your Spring Boot backend."
        target: 'http://localhost:8080', 

        // This line is necessary for the backend to accept the request
        changeOrigin: true, 
        
        // We don't need 'rewrite' because your Spring endpoints
        // already start with /api, so the path is a perfect match.
      }
    }
  }
  // --- END OF NEW SECTION ---
})