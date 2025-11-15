package com.xiong.travel.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 旅行攻略表实体
 */
@Data
@TableName("travel_strategy")
public class TravelStrategy implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 攻略ID（主键，自增）
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 作者ID（关联user表id，非空）
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 攻略标题（非空，最大200字符）
     */
    @TableField("title")
    private String title;

    /**
     * 封面图片URL（可选，展示攻略缩略图）
     */
    @TableField("cover_image")
    private String coverImage;

    /**
     * 攻略内容（非空，存储HTML格式文本，支持图文）
     */
    @TableField("content")
    private String content;

    /**
     * 内容摘要（可选，简介攻略核心信息）
     */
    @TableField("summary")
    private String summary;

    /**
     * 旅行目的地（可选，如"三亚"）
     */
    @TableField("destination")
    private String destination;

    /**
     * 旅行天数（可选，如3表示3天）
     */
    @TableField("travel_days")
    private Integer travelDays;

    /**
     * 人均预算（可选，精确到2位小数）
     */
    @TableField("budget")
    private BigDecimal budget;

    /**
     * 浏览量（默认0，统计查看次数）
     */
    @TableField("view_count")
    private Integer viewCount;

    /**
     * 点赞数（默认0，关联like表统计）
     */
    @TableField("like_count")
    private Integer likeCount;

    /**
     * 收藏数（默认0，关联collection表统计）
     */
    @TableField("collect_count")
    private Integer collectCount;

    /**
     * 评论数（默认0，关联comment表统计）
     */
    @TableField("comment_count")
    private Integer commentCount;

    /**
     * 攻略状态（1-正常，2-删除，默认1）
     */
    @TableField("status")
    private Integer status;

    /**
     * 创建时间（自动填充）
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 更新时间（自动填充）
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    /**
     * 作者用户名（非数据库字段，查询时联表获取）
     */
    @TableField(exist = false)
    private String authorUsername;

    /**
     * 作者头像（非数据库字段，查询时联表获取）
     */
    @TableField(exist = false)
    private String authorAvatar;

    /**
     * 热门排名（非数据库字段，用于前端显示）
     */
    @TableField(exist = false)
    private Integer hotRank;
}