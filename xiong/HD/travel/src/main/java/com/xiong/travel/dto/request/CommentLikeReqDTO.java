package com.xiong.travel.dto.request;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 评论点赞/取消点赞请求DTO
 */
@Data
public class CommentLikeReqDTO {

    /**
     * 评论ID（非空，关联comment表id）
     */
    @NotNull(message = "评论ID不能为空")
    private Long commentId;
}