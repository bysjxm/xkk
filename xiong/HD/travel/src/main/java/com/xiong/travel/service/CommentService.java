package com.xiong.travel.service;

import com.xiong.travel.common.Result;
import com.xiong.travel.dto.request.CommentLikeReqDTO;
import com.xiong.travel.dto.CommentPageQueryDTO;
import com.xiong.travel.dto.request.CommentPublishReqDTO;

public interface CommentService {

    // 发表评论/回复评论
    Result publishComment(CommentPublishReqDTO commentReq, Long userId);

    // 删除评论（仅评论作者可删除，软删除）
    Result deleteComment(Long commentId, Long userId);

    // 点赞评论（防重复点赞）
    Result likeComment(CommentLikeReqDTO likeReq, Long userId);

    // 取消点赞评论
    Result cancelLikeComment(CommentLikeReqDTO likeReq, Long userId);

    // 分页查询某攻略的评论列表（含用户信息、父评论信息、点赞状态）
    Result getStrategyComments(CommentPageQueryDTO queryDTO, Long userId);
}