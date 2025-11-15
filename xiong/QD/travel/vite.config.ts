import { fileURLToPath, URL } from 'node:url'

import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import vueDevTools from 'vite-plugin-vue-devtools'

export default defineConfig({
  plugins: [
    vue(),
    vueDevTools(),
  ],
      //代理配置（vite.config.ts）的作用是：拦截前端发出去的请求
  server: {
    port: 8081, // 固定端口为 8081（可自定义）  查看被占用端口的cmd命令   netstat -ano | findstr "8081"
    strictPort: true, // 强制使用指定端口，若端口被占用则报错（避免自动递增）
    proxy: {
      '/xiong': {
        target: 'http://localhost:8090/api', // 转发到后端服务器地址
        changeOrigin: true, 
        rewrite: (path) => path.replace(/^\/xiong/, '')
      },
      //头像等静态资源代理
      '/upload': {
        target: 'http://localhost:8090', 
        changeOrigin: true,
        rewrite: (path) => path
      }
    }
  },

  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    },
  },
})
