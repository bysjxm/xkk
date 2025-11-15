import type { PageDTO, PageResult } from './common';

/** 评论发表请求参数 */
export interface CommentPublishReqDTO {
  strategyId: number;
  content: string;
  parentId?: number; // 父评论ID，默认0
}

/** 评论点赞请求参数 */
export interface CommentLikeReqDTO {
  commentId: number;
}

/** 评论分页查询参数 */
export interface CommentPageQueryDTO extends PageDTO {
  strategyId: number;
  sort?: 'createTimeDesc'; // 排序方式，默认按时间降序
}

/** 评论用户简化信息 */
export interface CommentUserSimpleVO {
  id: number;
  username: string;
  avatar: string;
}

/** 父评论简化信息 */
export interface ParentCommentVO {
  id: number;
  user: CommentUserSimpleVO;
  content: string;
}

/** 评论响应类型 */
export interface CommentVO {
  id: number;
  strategyId: number;
  user: CommentUserSimpleVO;
  parentComment?: ParentCommentVO;
  content: string;
  likeCount: number;
  isLiked: boolean;
  createTime: string;
}