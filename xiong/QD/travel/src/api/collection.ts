import request from './request';
import type { PageDTO, PageResult } from '@/types/common';
import type { TravelStrategy } from '@/types/strategy';

/** 收藏攻略 */
export const collectStrategy = (strategyId: number) => {
  return request.post('/collection/add', { strategyId });
};

/** 取消收藏攻略 */
export const cancelCollectStrategy = (strategyId: number) => {
  return request.post('/collection/cancel', { strategyId });
};

/** 检查是否收藏攻略 */
export const checkCollectStatus = (strategyId: number) => {
  return request.get('/collection/check', { params: { strategyId } });
};

/** 获取用户收藏的攻略列表 */
export const getUserCollectedStrategies = (params: PageDTO) => {
  return request.get<PageResult<TravelStrategy>>('/collection/list', { params });
};