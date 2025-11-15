package com.xiong.travel.service;

import com.xiong.travel.common.Result;
import com.xiong.travel.dto.request.CollectionOperateReqDTO;
import com.xiong.travel.dto.PageDTO;


public interface CollectionService {

    // 收藏攻略（防重复收藏）
    Result collectStrategy(CollectionOperateReqDTO collectionReq, Long userId);

    // 取消收藏攻略
    Result cancelCollectStrategy(CollectionOperateReqDTO collectionReq, Long userId);

    // 检查用户是否已收藏某攻略
    Result checkCollectStatus(Long strategyId, Long userId);

    // 获取用户收藏的攻略列表（分页）
    Result getUserCollectedStrategies(PageDTO pageDTO, Long userId);
}