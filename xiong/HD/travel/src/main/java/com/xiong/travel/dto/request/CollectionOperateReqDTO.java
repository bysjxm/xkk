package com.xiong.travel.dto.request;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 收藏/取消收藏操作请求DTO
 */
@Data
public class CollectionOperateReqDTO {

    /**
     * 攻略ID（非空，关联travel_strategy表id）
     */
    @NotNull(message = "攻略ID不能为空")
    private Long strategyId;
}