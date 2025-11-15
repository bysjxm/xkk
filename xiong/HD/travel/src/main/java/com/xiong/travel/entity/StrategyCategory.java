package com.xiong.travel.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 攻略-分类关联表实体（多对多中间表）
 */
@Data
@TableName("strategy_category")
public class StrategyCategory implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 关联ID（主键，自增）
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 攻略ID（关联travel_strategy表id，非空）
     */
    @TableField("strategy_id")
    private Long strategyId;

    /**
     * 分类ID（关联category表id，非空）
     */
    @TableField("category_id")
    private Integer categoryId;

    /**
     * 创建时间（自动填充）
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 逻辑删除标记（可选，若需软删除可添加）
     * 注：数据库表未定义，若需启用需先添加字段
     */
    @TableLogic
    @TableField(exist = false) // 临时注释，若数据库添加字段则改为exist=true
    private Integer isDeleted;
}