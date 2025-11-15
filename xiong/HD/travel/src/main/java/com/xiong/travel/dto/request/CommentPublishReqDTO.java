package com.xiong.travel.dto.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * 发表/回复评论请求DTO
 */
@Data
public class CommentPublishReqDTO {

    /**
     * 攻略ID（非空，关联travel_strategy表id）
     */
    @NotNull(message = "攻略ID不能为空")
    private Long strategyId;

    /**
     * 父评论ID（0=一级评论，非0=回复某条评论，默认0）
     */
    private Long parentId = 0L;

    /**
     * 评论内容（非空，1-500字符，避免过长或无意义内容）
     */
    @NotBlank(message = "评论内容不能为空")
    @Size(min = 1, max = 500, message = "评论内容需在1-500字符之间")
    private String content;
}