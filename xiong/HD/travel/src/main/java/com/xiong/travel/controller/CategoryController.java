package com.xiong.travel.controller;

import com.xiong.travel.common.Result;
import com.xiong.travel.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    // 获取所有分类
    @GetMapping("/list")
    public Result getAllCategories() {
        // 1.接收参数
        // 2.调用业务
        Result result = categoryService.getAllCategories();
        // 3.返回结果
        return result;
    }

    // 获取分类详情
    @GetMapping("/getCategory/{id}")
    public Result getCategory(@PathVariable Long id) {
        // 1.接收参数
        // 2.调用业务
        Result result = categoryService.getCategory(id);
        // 3.返回结果
        return result;
    }

}
