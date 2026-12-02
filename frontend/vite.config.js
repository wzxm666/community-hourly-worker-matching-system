import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { fileURLToPath, URL } from 'node:url'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: { '@': fileURLToPath(new URL('./src', import.meta.url)) }
  },
  server: {
    port: 5173,
    open: true,
    proxy: {
      // 后端 Spring Boot 默认 8080，接口前缀 /api/v1
      '/api': { target: 'http://localhost:8080', changeOrigin: true }
    }
  }
})
