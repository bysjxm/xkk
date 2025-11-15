package com.xiong.travel.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 点赞表实体（用户-攻略点赞记录）
 */
@Data
@TableName("`like`") // 表名与关键字冲突，需用反引号
public class Like implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 点赞ID（主键，自增）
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
     * 创建时间（自动填充，记录点赞时间）
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}