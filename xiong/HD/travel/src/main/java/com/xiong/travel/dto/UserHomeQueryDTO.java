package com.xiong.travel.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 个人主页查询DTO（含目标用户ID和各分类分页参数）
 */
@Data
public class UserHomeQueryDTO {
    /**
     * 目标用户ID（必须，查询谁的主页）
     */
    @NotNull(message = "目标用户ID不能为空")
    private Long targetUserId;

    // 自己的攻略作品分页参数（默认第1页，10条/页）
    private Integer ownPageNum = 1;
    private Integer ownPageSize = 10;

    // 点赞的攻略作品分页参数
    private Integer likedPageNum = 1;
    private Integer likedPageSize = 10;

    // 收藏的攻略作品分页参数
    private Integer collectedPageNum = 1;
    private Integer collectedPageSize = 10;
}