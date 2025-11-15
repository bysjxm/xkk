import { type PageResult } from './common';
import { type TravelStrategy } from './strategy';

/** 用户登录请求参数 */
export interface LoginReq {
  username: string;
  password: string;
}

/** 用户注册请求参数 */
export interface RegisterReq {
  username: string;
  password: string;
}

/** 用户信息响应类型 */
export interface UserInfo {
  id: number;
  username: string;
  avatar: string;
  backgroundImage: string;
  introduction: string;
  status: number;
  createTime?: string;
}

/** 个人主页查询参数 */
export interface UserHomeQueryDTO {
  targetUserId: number;
  ownPageNum?: number;
  ownPageSize?: number;
  likedPageNum?: number;
  likedPageSize?: number;
  collectedPageNum?: number;
  collectedPageSize?: number;
}

/** 个人主页响应类型 */
export interface UserHomeVO {
  userId: number;
  username: string;
  avatar: string;
  backgroundImage: string;
  introduction: string;
  followCount: number;
  fanCount: number;
  totalLikeCount: number;
  isFollowed: boolean;
  followStatus: 'follow' | 'followed' | 'mutual';
  ownStrategyCount?: number;
  likeStrategyCount?: number;
  collectStrategyCount?: number;
  ownStrategies: PageResult<TravelStrategy>;
  likedStrategies: PageResult<TravelStrategy>;
  collectedStrategies: PageResult<TravelStrategy>;
}

/** 关注/粉丝列表项类型 */
export interface UserRelationVO {
  userId: number;
  username: string;
  avatar: string;
  operateBtnStatus: 'follow' | 'followed' | 'mutual';
  followTime?: string;
}


/** 登录响应类型 */
export interface LoginResponse {
  token: string;
  userId: number;
  username: string;
  avatar: string;
  backgroundImage: string;
  introduction: string;
  status: number;
}

/** 更新用户信息响应类型 */
export interface UpdateUserInfoResponse {
  id: number;
  username: string;
  avatar: string;
  backgroundImage: string;
  introduction: string;
  status: number;
  createTime?: string;
}