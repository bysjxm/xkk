package com.xiong.travel.controller;

import com.xiong.travel.common.Result;
import com.xiong.travel.dto.UserHomeQueryDTO;
import com.xiong.travel.service.UserHomeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/user/home")
public class UserHomeController {

    @Autowired
    private UserHomeService userHomeService;

    // 获取个人主页数据（支持他人访问，未登录也可查看）
    @GetMapping("/me")
    public Result getUserHomeData(@Validated UserHomeQueryDTO queryDTO, HttpServletRequest request) {
        // 1.接收参数，从request中获取当前登录用户ID
        Long currentUserId = (Long) request.getAttribute("currentUserId");
        System.out.println("当前登录用户ID：" + currentUserId);
        // 2.调用业务
        Result result = userHomeService.getUserHomeData(queryDTO, currentUserId);
        // 3.返回结果
        return result;
    }

    // 背景图上传
    @PostMapping("/background")
    public Result uploadBackgroundImage(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
        // 1.接收参数，仅提取当前登录用户ID（权限校验由AuthInterceptor提前完成）
        Long currentUserId = (Long) request.getAttribute("currentUserId");
        System.out.println("当前登录用户ID66666：" + currentUserId);
        // 2.调用业务
        Result result = userHomeService.uploadAndUpdateBackground(file, currentUserId);
        // 3.返回结果
        return result;
    }
}