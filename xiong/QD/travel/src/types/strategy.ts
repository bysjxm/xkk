import { type PageDTO, type PageResult } from './common';
import { type Category } from './category';
import { type UserInfo } from './user';

/** 攻略创建/更新请求参数 */
export interface StrategyReqDTO {
  id?: number; // 更新时必传
  title: string;
  coverImage: string;
  content: string;
  summary?: string;
  destination?: string;
  travelDays?: number;
  budget?: number;
  categoryIds: number[];
}

/** 攻略分页查询参数 */
export interface StrategyPageQueryDTO extends PageDTO {
  categoryId?: number; // 分类ID，0表示不筛选
  keyword?: string; // 搜索关键词（支持标题、摘要、目的地、作者用户名）
  sort?: 'viewDesc' | 'likeDesc' | 'createTimeDesc' | 'hotDesc';
}

/** 攻略信息类型 */
export interface TravelStrategy {
  id: number;
  userId: number;
  title: string;
  coverImage: string;
  content: string;
  summary?: string;
  destination?: string;
  travelDays?: number;
  budget?: number;
  viewCount: number;
  likeCount: number;
  collectCount: number;
  commentCount: number;
  createTime: string;
  updateTime?: string;
  author?: UserInfo; // 作者信息（详情页用）
  categories?: Category[]; // 关联分类（详情页用）

    // 用于列表页显示作者信息
  authorUsername?: string;
  authorAvatar?: string;

    // 热门排名（仅热门攻略有此字段）
  hotRank?: number;
}

/** 攻略详情响应类型 */
export interface StrategyDetail {
  strategy: TravelStrategy;
  author: UserInfo;
  categories: Category[];
}