package com.xiong.travel.dto.request;

import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.util.List;

@Data
public class StrategyReqDTO {
    // 更新时必传，创建时无需传
    private Long id;

    @NotBlank(message = "攻略标题不能为空")
    @Length(max = 200, message = "攻略标题不能超过200字符")
    private String title;

    // 封面图URL（前端上传后获取，非空）
    @NotBlank(message = "封面图片不能为空")
    private String coverImage;

    @NotBlank(message = "攻略内容不能为空")
    private String content;

    // 摘要可选，最大500字符
    @Length(max = 500, message = "内容摘要不能超过500字符")
    private String summary;

    private String destination;

    @PositiveOrZero(message = "旅行天数不能为负数")
    private Integer travelDays;

    @PositiveOrZero(message = "人均预算不能为负数")
    private BigDecimal budget;

    @NotNull(message = "至少选择一个分类")
    private List<Integer> categoryIds; // 关联的分类ID列表
}