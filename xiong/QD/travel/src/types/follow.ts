import type { PageDTO, PageResult } from './common';
import type { UserRelationVO } from './user';

/** 关注/取消关注请求参数 */
export interface FollowOperateReqDTO {
  targetUserId: number;
}

/** 关注统计响应类型 */
export interface FollowCountVO {
  followCount: number;
  fanCount: number;
}