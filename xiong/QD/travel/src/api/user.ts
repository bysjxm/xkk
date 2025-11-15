import request from './request';
import type { LoginReq, RegisterReq, UserInfo, UserHomeQueryDTO, UserHomeVO } from '@/types/user';

/** 登录 */
export const login = (data: LoginReq) => {
  return request.post('/user/login', data);
};

/** 注册 */
export const register = (data: RegisterReq) => {
  return request.post('/user/register', data);
};

/** 登出 */
export const logout = (token: string) => {
  return request.post('/user/logout');
};

/** 获取用户信息 */
export const getUserInfo = (userId: number) => {
  return request.get(`/user/getInfo/${userId}`);
};

/** 获取当前登录用户信息 */
export const getCurrentUserInfo = () => {
  return request.get('/user/getInfo/current');
};

/** 修改密码 */
export const updatePassword = (data: { id: number; password: string }) => {
  return request.put('/user/updatePassword', data);
};

/** 修改个人信息 */
export const updateInfo = (data: FormData) => {
  return request.post('/user/updateInfo', data, {
    headers: { 'Content-Type': 'multipart/form-data' }
  });
};

/** 获取个人主页数据 */
export const getUserHomeData = (params: UserHomeQueryDTO) => {
  return request.get('/user/home/me', { params });
};

/** 上传个人主页背景图 */
export const uploadBackground = (file: File) => {
  const formData = new FormData();
  formData.append('file', file);
  return request.post('/user/home/background', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  });
};