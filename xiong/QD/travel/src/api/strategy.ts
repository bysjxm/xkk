import request from './request';
import type { StrategyReqDTO, StrategyPageQueryDTO, StrategyDetail, TravelStrategy } from '@/types/strategy';
import type { PageDTO, PageResult } from '@/types/common';

/** 创建攻略 */
export const createStrategy = (data: FormData) => {
  return request.post('/strategy/createStrategy', data, {
    headers: { 'Content-Type': 'multipart/form-data' }
  });
};

/** 更新攻略 */
export const updateStrategy = (data: FormData) => {
  return request.put('/strategy/updateStrategy', data, {
    headers: { 'Content-Type': 'multipart/form-data' }
  });
};

/** 获取攻略详情 */
export const getStrategyDetail = (strategyId: number) => {
  return request.get(`/strategy/getStrategy/${strategyId}`);
};

/** 删除攻略 */
export const deleteStrategy = (strategyId: number) => {
  return request.delete(`/strategy/deleteStrategy/${strategyId}`);
};

/** 分页查询攻略 */
export const getStrategyPage = (params: StrategyPageQueryDTO) => {
  return request.get('/strategy/list', { params });
};

/** 获取用户发布的攻略 */
export const getUserStrategies = (userId: number, params: PageDTO) => {
  return request.get(`/strategy/user/${userId}`, { params });
};

/** 获取热门攻略 */
export const getHotStrategies = (limit?: number) => {
  return request.get('/strategy/getHot', { params: { limit } });
};

/** 获取关注的人的攻略列表(发现) */
export const getFollowedStrategies = (params: PageDTO) => {
  return request.get('/strategy/followed', { params });
};