package com.xiong.travel.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 粉丝/关注列表展示VO
 */
@Data
public class UserRelationVO {

    // 用户基础信息（用于头像点击跳转）
    private Long userId;
    private String username; // 昵称
    private String avatar;   // 头像URL

    // 操作按钮状态（前端根据该字段显示“回关”/“已关注”/“取关”）
    private String operateBtnStatus;

    // 关注时间（仅关注列表需要，粉丝列表可忽略）
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime followTime;
}