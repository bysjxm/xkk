import { createApp } from 'vue';
import { createPinia } from 'pinia';
import ElementPlus from 'element-plus';
import 'element-plus/dist/index.css';
import '@element-plus/icons-vue';
import App from './App.vue';
import router from './router';
import pinia from './store';
import zhCn from 'element-plus/es/locale/lang/zh-cn'; 
// 全局样式
import './assets/styles/global.scss';
import './assets/styles/variables.scss';

// 创建Vue应用
const app = createApp(App);

// 注册插件
app.use(pinia);
app.use(router);
// app.use(ElementPlus);
app.use(ElementPlus, {
  locale: zhCn, // 配置中文语言
});

// 挂载应用
app.mount('#app');