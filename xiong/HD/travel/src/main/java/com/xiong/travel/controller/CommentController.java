package com.xiong.travel.controller;

import com.xiong.travel.common.Result;
import com.xiong.travel.dto.request.CommentLikeReqDTO;
import com.xiong.travel.dto.CommentPageQueryDTO;
import com.xiong.travel.dto.request.CommentPublishReqDTO;
import com.xiong.travel.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/comment")
public class CommentController {

    @Autowired
    private CommentService commentService;

    // 发表评论/回复评论
    @PostMapping("/add")
    public Result publishComment(@Validated @RequestBody CommentPublishReqDTO commentReq, HttpServletRequest request) {
        // 1.接收参数，从请求属性提取当前登录用户ID（AuthInterceptor已存入）
        Long userId = (Long) request.getAttribute("currentUserId");
        // 2.调用业务
        Result result = commentService.publishComment(commentReq, userId);
        // 3.返回结果
        return result;
    }

    // 删除评论（仅作者可删除）
    @DeleteMapping("/delete/{commentId}")
    public Result deleteComment(@PathVariable Long commentId, HttpServletRequest request) {
        // 1.接收参数，从请求属性提取当前登录用户ID（AuthInterceptor已存入）
        Long userId = (Long) request.getAttribute("currentUserId");
        // 2.调用业务
        Result result = commentService.deleteComment(commentId, userId);
        // 3.返回结果
        return result;
    }

    // 点赞评论
    @PostMapping("/like")
    public Result likeComment(@Validated @RequestBody CommentLikeReqDTO likeReq, HttpServletRequest request) {
        // 1.接收参数，从请求属性提取当前登录用户ID（AuthInterceptor已存入）
        Long userId = (Long) request.getAttribute("currentUserId");
        // 2.调用业务
        Result result = commentService.likeComment(likeReq, userId);
        // 3.返回结果
        return result;
    }

    // 取消点赞评论
    @PostMapping("/like/cancel")
    public Result cancelLikeComment(@Validated @RequestBody CommentLikeReqDTO likeReq, HttpServletRequest request) {
        // 1.接收参数，从请求属性提取当前登录用户ID（AuthInterceptor已存入）
        Long userId = (Long) request.getAttribute("currentUserId");
        // 2.调用业务
        Result result = commentService.cancelLikeComment(likeReq, userId);
        // 3.返回结果
        return result;
    }

    // 分页查询某攻略的评论列表
    @GetMapping("/list")
    public Result getStrategyComments(@Validated CommentPageQueryDTO queryDTO, HttpServletRequest request) {
        // 1.接收参数，从请求属性提取当前登录用户ID（AuthInterceptor已存入）
        Long userId = (Long) request.getAttribute("currentUserId");
        // 2.调用业务
        Result result = commentService.getStrategyComments(queryDTO, userId);
        // 3.返回结果
        return result;
    }
}