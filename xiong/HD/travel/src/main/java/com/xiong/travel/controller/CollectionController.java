package com.xiong.travel.controller;

import com.xiong.travel.common.Result;
import com.xiong.travel.dto.PageDTO;
import com.xiong.travel.dto.request.CollectionOperateReqDTO;
import com.xiong.travel.service.CollectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;


@RestController
@RequestMapping("/api/collection")
public class CollectionController {

    @Autowired
    private CollectionService collectionService;

    // 收藏攻略
    @PostMapping("/add")
    public Result collectStrategy(@Validated @RequestBody CollectionOperateReqDTO collectionReq, HttpServletRequest request) {
        // 1.接收参数，从请求属性提取当前登录用户ID（AuthInterceptor已存入）
        Long userId = (Long) request.getAttribute("currentUserId");
        // 2.调用业务
        Result result = collectionService.collectStrategy(collectionReq, userId);
        // 3.返回结果
        return result;
    }

    // 取消收藏攻略
    @PostMapping("/cancel")
    public Result cancelCollectStrategy(@Validated @RequestBody CollectionOperateReqDTO collectionReq, HttpServletRequest request) {
        // 1.接收参数，从请求属性提取当前登录用户ID（AuthInterceptor已存入）
        Long userId = (Long) request.getAttribute("currentUserId");
        // 2.调用业务
        Result result = collectionService.cancelCollectStrategy(collectionReq, userId);
        // 3.返回结果
        return result;
    }

    // 检查用户是否已收藏某攻略
    @GetMapping("/check")
    public Result checkCollectStatus(@RequestParam Long strategyId, HttpServletRequest request) {
        // 1.接收参数，从请求属性提取当前登录用户ID（AuthInterceptor已存入）
        Long userId = (Long) request.getAttribute("currentUserId");
        // 2.调用业务
        Result result = collectionService.checkCollectStatus(strategyId, userId);
        // 3.返回结果
        return result;
    }

    // 获取用户收藏的攻略列表（分页）
    @GetMapping("/list")
    public Result getUserCollectedStrategies(PageDTO pageDTO, HttpServletRequest request) {
        // 1.接收参数，从请求属性提取当前登录用户ID（AuthInterceptor已存入）
        Long userId = (Long) request.getAttribute("currentUserId");
        // 2.调用业务
        Result result = collectionService.getUserCollectedStrategies(pageDTO, userId);
        // 3.返回结果
        return result;
    }
}