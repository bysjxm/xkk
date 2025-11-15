package com.xiong.travel.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 攻略分类表实体
 */
@Data
@TableName("category")
public class Category implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 分类ID（主键，自增）
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 分类名称（非空，如"国内游"）
     */
    @TableField("name")
    private String name;

    /**
     * 分类描述（可选，说明分类含义）
     */
    @TableField("description")
    private String description;

    /**
     * 排序序号（默认0，用于前端展示排序）
     */
    @TableField("sort")
    private Integer sort;

    /**
     * 分类状态（1-启用，2-禁用，默认1）
     */
    @TableField("status")
    private Integer status;

    /**
     * 创建时间（自动填充）
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}