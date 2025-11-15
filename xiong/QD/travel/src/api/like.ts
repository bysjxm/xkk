import request from './request';
import type { PageDTO, PageResult } from '@/types/common';
import type { TravelStrategy } from '@/types/strategy';

/** 点赞攻略 */
export const likeStrategy = (strategyId: number) => {
  return request.post('/like/add', { strategyId });
};

/** 取消点赞攻略 */
export const cancelLikeStrategy = (strategyId: number) => {
  return request.post('/like/cancel', { strategyId });
};

/** 检查是否点赞攻略 */
export const checkLikeStatus = (strategyId: number) => {
  return request.get('/like/check', { params: { strategyId } });
};

/** 获取用户点赞的攻略列表 */
export const getUserLikedStrategies = (params: PageDTO) => {
  return request.get<PageResult<TravelStrategy>>('/like/list', { params });
};