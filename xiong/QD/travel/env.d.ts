/// <reference types="vite/client" />

// 声明.vue文件类型，避免TS报错
declare module '*.vue' {
  import type { DefineComponent } from 'vue'
  const component: DefineComponent<{}, {}, any>
  export default component
}

// 声明环境变量类型
interface ImportMetaEnv {
  readonly VITE_APP_BASE_URL: string
  // 其他环境变量...
}

interface ImportMeta {
  readonly env: ImportMetaEnv
}