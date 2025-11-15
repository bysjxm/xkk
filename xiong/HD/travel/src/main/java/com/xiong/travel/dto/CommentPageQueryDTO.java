package com.xiong.travel.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 攻略评论分页查询DTO
 */
@Data
public class CommentPageQueryDTO {

    /**
     * 攻略ID（非空，查询该攻略下的所有评论）
     */
    @NotNull(message = "攻略ID不能为空")
    private Long strategyId;

    /**
     * 当前页码默认1
     */
    private Integer pageNum = 1;

    /**
     * 每页条数默认10
     */
    private Integer pageSize = 10;

    /**
     * 排序方式（createTimeDesc=按时间降序，默认该值；其他值按默认处理）
     */
    private String sort = "createTimeDesc";
}