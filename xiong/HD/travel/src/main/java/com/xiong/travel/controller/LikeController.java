package com.xiong.travel.controller;

import com.xiong.travel.common.Result;
import com.xiong.travel.dto.PageDTO;
import com.xiong.travel.dto.request.LikeOperateReqDTO;
import com.xiong.travel.service.LikeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;


@RestController
@RequestMapping("/api/like")
public class LikeController {

    @Autowired
    private LikeService likeService;

    // 点赞攻略
    @PostMapping("/add")
    public Result likeStrategy(@Validated @RequestBody LikeOperateReqDTO likeReq, HttpServletRequest request) {
        // 1.接收参数，从请求属性中提取当前登录用户ID（AuthInterceptor已将userId存入request）
        Long userId = (Long) request.getAttribute("currentUserId");
        // 2.调用业务
        Result result = likeService.likeStrategy(likeReq, userId);
        // 3.返回结果
        return result;
    }

    // 取消点赞攻略
    @PostMapping("/cancel")
    public Result cancelLikeStrategy(@Validated @RequestBody LikeOperateReqDTO likeReq, HttpServletRequest request) {
        // 1.接收参数，从请求属性中提取当前登录用户ID（AuthInterceptor已将userId存入request）
        Long userId = (Long) request.getAttribute("currentUserId");
        // 2.调用业务
        Result result = likeService.cancelLikeStrategy(likeReq, userId);
        // 3.返回结果
        return result;
    }

    // 检查用户是否已点赞某攻略
    @GetMapping("/check")
    public Result checkLikeStatus(@RequestParam Long strategyId, HttpServletRequest request) {
        // 1.接收参数，从请求属性中提取当前登录用户ID（AuthInterceptor已将userId存入request）
        Long userId = (Long) request.getAttribute("currentUserId");
        // 2.调用业务
        Result result = likeService.checkLikeStatus(strategyId, userId);
        // 3.返回结果
        return result;
    }

    // 获取用户点赞的攻略列表（分页）
    @GetMapping("/list")
    public Result getUserLikedStrategies(PageDTO pageDTO, HttpServletRequest request) {
        // 1.接收参数，从请求属性中提取当前登录用户ID（AuthInterceptor已将userId存入request）
        Long userId = (Long) request.getAttribute("currentUserId");
        // 2.调用业务
        Result result = likeService.getUserLikedStrategies(pageDTO, userId);
        // 3.返回结果
        return result;
    }
}