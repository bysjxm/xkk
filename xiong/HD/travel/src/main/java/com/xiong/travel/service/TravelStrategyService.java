package com.xiong.travel.service;

import com.xiong.travel.common.Result;
import com.xiong.travel.dto.PageDTO;
import com.xiong.travel.dto.StrategyPageQueryDTO;
import com.xiong.travel.dto.request.StrategyReqDTO;
import org.springframework.web.multipart.MultipartFile;

public interface TravelStrategyService {

    // 创建攻略（集成封面图上传）
    Result createStrategy(StrategyReqDTO strategyReq, Long userId, MultipartFile coverFile);

    // 更新攻略（集成封面图上传）
    Result updateStrategy(StrategyReqDTO strategyReq, Long userId, MultipartFile coverFile);

    // 获取攻略详情（含作者信息+分类信息）
    Result getStrategyDetail(Long strategyId);

    // 删除攻略（软删除，更新status为2）
    Result deleteStrategy(Long strategyId, Long userId);

    // 分页查询攻略（支持分类筛选、关键词搜索、排序）
    Result getStrategyPage(StrategyPageQueryDTO strategyDTO);

    // 查询用户发布的攻略
    Result getUserStrategies(Long userId, PageDTO pageDTO);

    // 获取热门攻略（按浏览量/点赞数排序，取前limit条）
    Result getHotStrategies(Integer limit);

    // 获取关注的人的攻略列表（分页）
    Result getFollowedStrategies(PageDTO pageDTO, Long userId);
}