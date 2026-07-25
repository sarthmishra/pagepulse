import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// Vite config: registers the React plugin so .jsx files and Fast Refresh work.
export default defineConfig({
  plugins: [react()],
})
