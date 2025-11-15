import axios, { type InternalAxiosRequestConfig, AxiosError, type AxiosResponse } from 'axios';
import { ElMessage, ElLoading } from 'element-plus';
import { useUserStore } from '@/store/modules/userStore';

// 创建axios实例
const request = axios.create({
  baseURL: '/xiong', // 与vite.config.ts代理配置匹配
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json;charset=UTF-8'
  }
});

// 加载状态管理（避免重复加载）
let loadingInstance: any = null;
let requestCount = 0;

// 防止重复跳转的标记
let isRedirecting = false;

// 请求拦截器：添加Token、加载状态
request.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    // 显示加载状态
    if (requestCount === 0) {
      loadingInstance = ElLoading.service({
        lock: true,
        text: '加载中...',
        background: 'rgba(0, 0, 0, 0.1)'
      });
    }
    requestCount++;

    // 添加Token（从Pinia中获取）
    const userStore = useUserStore();
    if (userStore.token) {
      config.headers.Authorization = `Bearer ${userStore.token}`;
    }

    return config;
  },
  (error: AxiosError) => {
    // 关闭加载状态
    if (requestCount > 0) {
      requestCount--;
      if (requestCount === 0) {
        loadingInstance.close();
      }
    }

    ElMessage.error('请求发送失败，请稍后再试');
    return Promise.reject(error);
  }
);

// 响应拦截器：统一错误处理、关闭加载状态
request.interceptors.response.use(
  (response: AxiosResponse) => {
    // 关闭加载状态
    if (requestCount > 0) {
      requestCount--;
      if (requestCount === 0) {
        loadingInstance.close();
      }
    }

    const res = response.data;
    // 统一响应格式处理（与后端Result类匹配）
    if (res.code !== 200) {
      // 未登录（401）：跳转登录页
      if (res.code === 401) {
        const userStore = useUserStore();
        userStore.logout(); // 清除Token
        
        // 避免重复跳转：检查当前页面是否为登录页且不在跳转过程中
        if (window.location.pathname !== '/login' && !isRedirecting) {
          isRedirecting = true;
          setTimeout(() => {
            window.location.href = '/login';
            isRedirecting = false;
          }, 100);
        }
        ElMessage.error(res.msg || '登录已过期，请重新登录');
      } else {
        ElMessage.error(res.msg || '操作失败');
      }
      return Promise.reject(res);
    }
    return res.data; // 直接返回data字段（简化前端使用）
  },
  (error: AxiosError) => {
    // 关闭加载状态
    if (requestCount > 0) {
      requestCount--;
      if (requestCount === 0) {
        loadingInstance.close();
      }
    }

    // 网络错误处理
    if (!error.response) {
      ElMessage.error('网络异常，请检查网络连接');
    } else {
      // 处理401错误
      if (error.response.status === 401) {
        const userStore = useUserStore();
        userStore.logout();
        // 避免重复跳转
        if (window.location.pathname !== '/login' && !isRedirecting) {
          isRedirecting = true;
          setTimeout(() => {
            window.location.href = '/login';
            isRedirecting = false;
          }, 100);
        }
      } else {
        ElMessage.error(`请求错误：${error.response.status}`);
      }
    }
    return Promise.reject(error);
  }
);

export default request;