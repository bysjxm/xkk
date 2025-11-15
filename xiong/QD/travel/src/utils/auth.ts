import { useUserStore } from '@/store/modules/userStore';

/** 检查是否登录 */
export const isLogin = (): boolean => {
  const userStore = useUserStore();
  return !!userStore.token && !!userStore.userInfo;
};

/** 未登录跳转 */
export const redirectToLogin = (): void => {
  if (!isLogin() && window.location.pathname !== '/login') {
    window.location.href = '/login';
  }
};

/** 获取当前登录用户ID */
export const getCurrentUserId = (): number | null => {
  const userStore = useUserStore();
  return userStore.userInfo?.id || null;
};