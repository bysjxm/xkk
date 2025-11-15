package com.xiong.travel.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
/**
 * 关注表
 */
@Data
@TableName("follow")
public class Follow implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    // 关注者ID（用户A）
    @TableField("from_user_id")
    private Long fromUserId;

    // 被关注者ID（用户B）
    @TableField("to_user_id")
    private Long toUserId;

    // 关注时间（自动填充）
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}