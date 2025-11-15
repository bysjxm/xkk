package com.xiong.travel.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xiong.travel.common.Result;
import com.xiong.travel.entity.Category;
import com.xiong.travel.mapper.CategoryMapper;
import com.xiong.travel.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;

    // 获取所有分类
    @Override
    public Result getAllCategories() {
        // 1. 构建查询条件：仅查询启用状态，按排序号升序
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getStatus, 1);
        wrapper.orderByAsc(Category::getSort); // 按sort字段升序，保证前端展示顺序

        // 2. 执行查询
        List<Category> categoryList = categoryMapper.selectList(wrapper);

        return Result.success("获取分类列表成功", categoryList);
    }

    // 获取分类详情
    @Override
    public Result getCategory(Long id) {
        // 1. 校验分类ID非空
        if (id == null) {
            return Result.paramError("分类ID无效");
        }

        // 2. 按ID查询分类
        Category category = categoryMapper.selectById(id);

        // 3. 校验分类是否存在
        if (category == null) {
            return Result.notFound("该分类不存在");
        }

        return Result.success("获取分类详情成功", category);
    }
}
