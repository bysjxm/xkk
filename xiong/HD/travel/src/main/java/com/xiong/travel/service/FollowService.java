package com.xiong.travel.service;

import com.xiong.travel.common.Result;
import com.xiong.travel.dto.PageDTO;
import com.xiong.travel.dto.request.FollowOperateReqDTO;

public interface FollowService {

    // 关注用户（防重复关注）
    Result followUser(FollowOperateReqDTO followReq, Long currentUserId);

    // 取消关注用户
    Result cancelFollowUser(FollowOperateReqDTO followReq, Long currentUserId);

    // 统计用户的关注数（关注了多少人）
    Result countFollow(Long userId);

    // 统计用户的粉丝数（多少人关注他）
    Result countFan(Long userId);

    // 检查当前用户是否已关注目标用户
    Result checkFollowStatus(Long currentUserId, Long targetUserId);

    // 获取用户的关注列表（分页）
    Result getFollowList(Long userId, Long currentUserId, PageDTO pageDTO);

    // 获取用户的粉丝列表（分页）
    Result getFanList(Long userId, Long currentUserId, PageDTO pageDTO);
}