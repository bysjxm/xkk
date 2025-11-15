package com.xiong.travel.service;

import com.xiong.travel.common.Result;
import com.xiong.travel.dto.PageDTO;
import com.xiong.travel.dto.request.LikeOperateReqDTO;

public interface LikeService {

    // 点赞攻略（防重复点赞）
    Result likeStrategy(LikeOperateReqDTO likeReq, Long userId);

    // 取消点赞攻略
    Result cancelLikeStrategy(LikeOperateReqDTO likeReq, Long userId);

    // 检查用户是否已点赞某攻略
    Result checkLikeStatus(Long strategyId, Long userId);

    // 获取用户点赞的攻略列表（分页）
    Result getUserLikedStrategies(PageDTO pageDTO, Long userId);
}