import { defineStore } from 'pinia';
import { ref } from 'vue';
import type { UserInfo, LoginResponse } from '@/types/user';
import { login, register, logout, getCurrentUserInfo, getUserInfo } from '@/api/user';

export const useUserStore = defineStore('user', () => {
  // 状态
  const token = ref<string | null>(localStorage.getItem('token'));
  const userInfo = ref<UserInfo | null>(null);

  // actions：登录
  const loginAction = async (username: string, password: string) => {
    const res = await login({ username, password }) as unknown as LoginResponse;
    token.value = res.token;
    userInfo.value = {
      id: res.userId,
      username: res.username,
      avatar: res.avatar,
      backgroundImage: res.backgroundImage || '/upload/background/default.png',
      introduction: res.introduction || 'ta好懒，啥也没写',
      status: res.status || 1
    };
    // 存储Token到本地
    localStorage.setItem('token', res.token);
    return res;
  };

  // actions：注册
  const registerAction = async (username: string, password: string) => {
    return await register({ username, password });
  };

  // actions：登出（增强版）
  const logoutAction = async () => {
    try {
      if (token.value) {
        await logout(token.value);
      }
    } catch (error) {
      console.error('登出接口调用失败:', error);
    } finally {
      // 确保清除所有状态，无论接口调用是否成功
      token.value = null;
      userInfo.value = null;
      localStorage.removeItem('token');
      sessionStorage.clear(); // 清除sessionStorage
      
      console.log('用户已登出，Token已清除');
    }
  };

  // actions：获取当前用户信息（增强版）
  const getCurrentUserInfoAction = async () => {
    try {
      const res = await getCurrentUserInfo() as unknown as UserInfo;
      if (res && res.id) {
        userInfo.value = res;
        return res;
      } else {
        throw new Error('获取用户信息失败：返回数据不完整');
      }
    } catch (error) {
      console.error('获取当前用户信息失败:', error);
      // 如果获取失败，清除token要求重新登录
      await logoutAction();
      throw error;
    }
  };

  // actions：获取指定用户信息
  const getUserInfoAction = async (userId: number) => {
    try {
      const res = await getUserInfo(userId) as unknown as UserInfo;
      if (!res) {
        throw new Error('用户不存在');
      }
      return res;
    } catch (error) {
      console.error(`获取用户${userId}信息失败:`, error);
      throw error;
    }
  };

  return {
    token,
    userInfo,
    login: loginAction,
    register: registerAction,
    logout: logoutAction,
    getCurrentUserInfo: getCurrentUserInfoAction,
    getUserInfo: getUserInfoAction
  };
});