package com.xiong.travel.controller;

import com.xiong.travel.common.Result;
import com.xiong.travel.dto.PageDTO;
import com.xiong.travel.dto.request.FollowOperateReqDTO;
import com.xiong.travel.service.FollowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/follow")
public class FollowController {

    @Autowired
    private FollowService followService;

    // 关注用户
    @PostMapping("/add")
    public Result followUser(@Validated @RequestBody FollowOperateReqDTO followReq, HttpServletRequest request) {
        // 1.接收参数，从请求属性提取当前登录用户ID（AuthInterceptor已提前存入）
        Long currentUserId = (Long) request.getAttribute("currentUserId");
        // 2.调用业务
        Result result = followService.followUser(followReq, currentUserId);
        // 3.返回结果
        return result;
    }

    // 取消关注用户
    @PostMapping("/cancel")
    public Result cancelFollowUser(@Validated @RequestBody FollowOperateReqDTO followReq, HttpServletRequest request) {
        // 1.接收参数，从请求属性提取当前登录用户ID（AuthInterceptor已提前存入）
        Long currentUserId = (Long) request.getAttribute("currentUserId");
        // 2.调用业务
        Result result = followService.cancelFollowUser(followReq, currentUserId);
        // 3.返回结果
        return result;
    }

    // 检查当前用户是否已关注目标用户
    @GetMapping("/check")
    public Result checkFollowStatus(@RequestParam @Validated Long targetUserId, HttpServletRequest request) {
        // 1.接收参数，从请求属性提取当前登录用户ID（AuthInterceptor已提前存入）
        Long currentUserId = (Long) request.getAttribute("currentUserId");
        // 2.调用业务
        Result result = followService.checkFollowStatus(currentUserId, targetUserId);
        // 3.返回结果
        return result;
    }

    // 统计用户的关注数（关注了多少人）
    @GetMapping("/count/follow")
    public Result countFollow(@RequestParam @Validated Long userId) {
        // 1.接收参数
        // 2.调用业务
        Result result = followService.countFollow(userId);
        // 3.返回结果
        return result;
    }

    // 统计用户的粉丝数（多少人关注他）
    @GetMapping("/count/fan")
    public Result countFan(@RequestParam @Validated Long userId) {
        // 1.接收参数
        // 2.调用业务
        Result result = followService.countFan(userId);
        // 3.返回结果
        return result;
    }

    // 获取用户的关注列表（分页）
    @GetMapping("/list/follow")
    public Result getFollowList(@RequestParam @Validated Long userId, PageDTO pageDTO, HttpServletRequest request) {
        // 1.接收参数，从请求中提取当前登录用户ID（未登录则为null）
        Long currentUserId = (Long) request.getAttribute("currentUserId");
        // 2.调用业务
        Result result = followService.getFollowList(userId, currentUserId, pageDTO);
        // 3.返回结果
        return result;
    }

    // 获取用户的粉丝列表（分页）
    @GetMapping("/list/fan")
    public Result getFanList(@RequestParam @Validated Long userId, PageDTO pageDTO, HttpServletRequest request) {
        // 1.接收参数，从请求中提取当前登录用户ID（未登录则为null）
        Long currentUserId = (Long) request.getAttribute("currentUserId");
        // 2.调用业务
        Result result = followService.getFanList(userId, currentUserId, pageDTO);
        return result;
    }
}