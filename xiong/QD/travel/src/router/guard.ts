import type { Router } from 'vue-router';
import { useUserStore } from '@/store/modules/userStore';
import { isLogin } from '@/utils/auth';

// 白名单：无需登录即可访问的路由
const whiteList = ['/login', '/register', '/', '/strategy/list', '/strategy/detail/:id','/user/home/:id'];

// 侧边栏中需要登录的路由
const sidebarAuthRoutes = [
  '/user/strategies',
  '/user/likes', 
  '/user/collections',
  '/user/follow',
  '/user/fan',
  '/strategy/followed'
];

// 防止循环跳转的标记
let isHandlingAuth = false;

export const setupRouterGuard = (router: Router) => {
  // 前置守卫：登录校验
  router.beforeEach(async (to, from, next) => {
    // 如果正在处理认证，直接放行
    if (isHandlingAuth) {
      next();
      return;
    }

    const userStore = useUserStore();
    
    try {
      isHandlingAuth = true;

      // 初始化用户信息：已登录但用户信息为空时
      if (userStore.token && !userStore.userInfo) {
        try {
          // 使用正确的获取当前用户信息方法
          await userStore.getCurrentUserInfo();
        } catch (error) {
          console.error('用户信息初始化失败:', error);
          // 初始化失败时清除token，要求重新登录
          await userStore.logout();
          
          // 如果当前不在登录页，才跳转
          if (to.path !== '/login') {
            next(`/login?redirect=${to.fullPath}`);
          } else {
            next();
          }
          return;
        }
      }

      // 1. 已登录：禁止访问登录/注册页
      if (isLogin() && ['/login', '/register'].includes(to.path)) {
        next('/');
        return;
      }

      // 2. 未登录：白名单外路由跳转登录页
      if (!isLogin()) {
        const isInWhiteList = whiteList.some(path => {
          // 处理动态路由（如/strategy/detail/:id）
          if (path.includes(':')) {
            const reg = new RegExp(`^${path.replace(/:(\w+)/, '\\w+')}$`);
            return reg.test(to.path);
          }
          return path === to.path;
        });
        
        // 检查是否是侧边栏中需要登录的路由
        const isSidebarAuthRoute = sidebarAuthRoutes.some(path => {
          if (path.includes(':')) {
            const reg = new RegExp(`^${path.replace(/:(\w+)/, '\\w+')}$`);
            return reg.test(to.path);
          }
          return path === to.path;
        });
        
        if (!isInWhiteList || isSidebarAuthRoute) {
          // 如果当前不在登录页，才跳转
          if (to.path !== '/login') {
            next(`/login?redirect=${to.fullPath}`);
          } else {
            next();
          }
          return;
        }
      }

      next();
    } finally {
      isHandlingAuth = false;
    }
  });

  // 后置守卫：页面标题设置
  router.afterEach((to) => {
    const titleMap: Record<string, string> = {
      '/': '首页',
      '/login': '登录',
      '/register': '注册',
      '/strategy/list': '发现',
      '/strategy/detail/:id': '攻略详情',
      '/strategy/create': '创建攻略',
      '/strategy/edit/:id': '编辑攻略',
      '/strategy/followed': '关注动态', 
      '/user/home/:id': '我的',
      '/user/profile': '个人资料',
      '/user/likes': '我的点赞',
      '/user/strategies': '我的攻略',
      '/user/collections': '我的收藏',
      '/user/follow': '我的关注',
      '/user/fan': '我的粉丝'
    };

    // 设置页面标题
    for (const [path, title] of Object.entries(titleMap)) {
      if (path.includes(':')) {
        const reg = new RegExp(`^${path.replace(/:(\w+)/, '\\w+')}$`);
        if (reg.test(to.path)) {
          document.title = title;
          break;
        }
      } else if (path === to.path) {
        document.title = title;
        break;
      }
    }
  });
};