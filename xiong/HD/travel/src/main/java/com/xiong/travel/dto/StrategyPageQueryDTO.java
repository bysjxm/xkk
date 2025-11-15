package com.xiong.travel.dto;

import lombok.Data;
import org.hibernate.validator.constraints.Length;

@Data
public class StrategyPageQueryDTO {

    /**
     * 分类ID：可选，0或null表示不筛选分类（与数据库category表id对应）
     */
    private Integer categoryId;

    /**
     * 搜索关键词：可选，匹配攻略标题、摘要、目的地、用户名（最多50字符，避免无效搜索）
     */
    @Length(max = 50, message = "搜索关键词不能超过50字符")
    private String keyword;

    /**
     * 排序方式：可选，默认按创建时间降序
     * 取值范围：viewDesc(浏览量降序)、likeDesc(点赞数降序)、createTimeDesc(创建时间降序)、hotDesc(热度降序)
     */
    private String sort = "createTimeDesc";

    private Integer pageNum = 1;  // 默认页码

    private Integer pageSize = 10; // 默认每页条数
}
