package com.xiong.travel.service;

import com.xiong.travel.common.Result;

public interface CategoryService {

    // 获取所有分类
    Result getAllCategories();

    // 获取分类详情
    Result getCategory(Long id);
}
