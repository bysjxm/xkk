package com.xiong.travel.dto.request;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 关注/取消关注操作请求DTO
 * 用于接收“当前登录用户关注/取消关注目标用户”的核心参数
 */
@Data
public class FollowOperateReqDTO {

    /**
     * 目标用户ID（被关注者/被取消关注者的ID，关联user表id）
     * 约束：非空（必须指定关注哪个用户），且需在Service层进一步校验“目标用户存在且状态正常”
     */
    @NotNull(message = "目标用户ID不能为空")
    private Long targetUserId;
}