package com.xiong.travel.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 评论表实体（用户对攻略的评论）
 */
@Data
@TableName("comment")
public class Comment implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 评论ID（主键，自增）
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 攻略ID（关联travel_strategy表id，非空）
     */
    @TableField("strategy_id")
    private Long strategyId;

    /**
     * 用户ID（关联user表id，非空）
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 父评论ID（0表示一级评论，非0表示回复某条评论）
     */
    @TableField("parent_id")
    private Long parentId;

    /**
     * 评论内容（非空，存储用户评论文本）
     */
    @TableField("content")
    private String content;

    /**
     * 评论点赞数（默认0，统计其他用户对该评论的点赞）
     */
    @TableField("like_count")
    private Integer likeCount;

    /**
     * 评论状态（1-正常，2-删除，默认1）
     */
    @TableField("status")
    private Integer status;

    /**
     * 创建时间（自动填充，记录评论时间）
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}