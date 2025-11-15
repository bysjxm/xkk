package com.xiong.travel.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户表实体
 */
@Data
@TableName("user") // 映射数据库表名
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID（主键，自增）
     */
    @TableId(value = "id", type = IdType.AUTO) // 主键自动生成策略
    private Long id;

    /**
     * 用户名（唯一，非空）
     */
    @TableField("username")
    @NotBlank(message = "用户名不能为空")
    @Length(min = 3, max = 20, message = "用户名长度必须在3-20之间")
    private String username;

    /**
     * 加密密码（非空，存储BCrypt加密后的密码）
     */
    @TableField("password")
    @NotBlank(message = "密码不能为空")
    @Length(min = 6, max = 32, message = "密码长度必须在6-32之间")
    private String password;

    /**
     * 头像URL（默认：/upload/avatar/user.png）
     */
    @TableField("avatar")
    private String avatar;

    /**
     * 主页背景图URL（默认：/upload/background/default.png）
     */
    @TableField("background_image")
    private String backgroundImage;

    /**
     * 个人简介（可选，最大200字符）
     */
    @TableField("introduction")
    private String introduction = "ta好懒，啥也没写";

    /**
     * 账号状态（1-正常，2-禁用，默认1）
     */
    @TableField("status")
    private Integer status;

    /**
     * 创建时间（自动填充，无需手动设置）
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT) // 插入时自动填充
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 更新时间（自动填充，更新时自动更新）
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE) // 插入和更新时自动填充
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}