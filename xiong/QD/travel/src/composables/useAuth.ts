import { computed } from 'vue';
import { useUserStore } from '@/store/modules/userStore';
import { redirectToLogin } from '@/utils/auth';

export const useAuth = () => {
  const userStore = useUserStore();

  // 是否登录
  const isLogin = computed(() => !!userStore.token);

  // 当前用户信息
  const currentUser = computed(() => userStore.userInfo);

  // 登录校验：未登录则跳转
  const requireAuth = () => {
    if (!isLogin.value) {
      redirectToLogin();
      return false;
    }
    return true;
  };

  return {
    isLogin,
    currentUser,
    requireAuth
  };
};