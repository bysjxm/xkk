import request from './request';
import type { FollowOperateReqDTO, FollowCountVO } from '@/types/follow';
import type { PageDTO, PageResult } from '@/types/common';
import type { UserRelationVO } from '@/types/user';

/** 关注用户 */
export const followUser = (targetUserId: number) => {
  return request.post<FollowCountVO>('/follow/add', { targetUserId });
};

/** 取消关注用户 */
export const cancelFollowUser = (targetUserId: number) => {
  return request.post<FollowCountVO>('/follow/cancel', { targetUserId });
};

/** 检查关注状态 */
export const checkFollowStatus = (targetUserId: number) => {
  return request.get<boolean>('/follow/check', { params: { targetUserId } });
};

/** 统计关注数 */
export const countFollow = (userId: number) => {
  return request.get<number>('/follow/count/follow', { params: { userId } });
};

/** 统计粉丝数 */
export const countFan = (userId: number) => {
  return request.get<number>('/follow/count/fan', { params: { userId } });
};

/** 获取关注列表 */
export const getFollowList = (userId: number, params: PageDTO) => {
  return request.get<PageResult<UserRelationVO>>('/follow/list/follow', {
    params: { userId, ...params }
  });
};

/** 获取粉丝列表 */
export const getFanList = (userId: number, params: PageDTO) => {
  return request.get<PageResult<UserRelationVO>>('/follow/list/fan', {
    params: { userId, ...params }
  });
};