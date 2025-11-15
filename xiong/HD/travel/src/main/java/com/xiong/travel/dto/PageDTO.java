package com.xiong.travel.dto;

import lombok.Data;

@Data
public class PageDTO {

    private Integer pageNum = 1;  // 默认页码

    private Integer pageSize = 10; // 默认每页条数
}
