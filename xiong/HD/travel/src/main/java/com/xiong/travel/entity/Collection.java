package com.xiong.travel.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 收藏表实体（用户-攻略收藏记录）
 */
@Data
@TableName("collection")
public class Collection implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 收藏ID（主键，自增）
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
     * 创建时间（自动填充，记录收藏时间）
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}