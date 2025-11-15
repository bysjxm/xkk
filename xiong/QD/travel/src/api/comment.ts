import request from './request';
import type { CommentPageQueryDTO, CommentPublishReqDTO, CommentVO } from '@/types/comment';
import type { PageResult } from '@/types/common';

/** 发表评论/回复 */
export const publishComment = (data: CommentPublishReqDTO) => {
  return request.post('/comment/add', data);
};

/** 删除评论 */
export const deleteComment = (commentId: number) => {
  return request.delete(`/comment/delete/${commentId}`);
};

/** 点赞评论 */
export const likeComment = (commentId: number) => {
  return request.post('/comment/like', { commentId });
};

/** 取消点赞评论 */
export const cancelLikeComment = (commentId: number) => {
  return request.post('/comment/like/cancel', { commentId });
};

/** 获取攻略的评论列表 */
export const getStrategyComments = (params: CommentPageQueryDTO) => {
  return request.get<PageResult<CommentVO>>('/comment/list', { params });
};