package com.xiong.travel.controller;

import com.xiong.travel.common.Result;
import com.xiong.travel.entity.User;
import com.xiong.travel.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    // 登录
    @PostMapping("/login")
    public Result login(@Validated @RequestBody User user) {
        // 1.接收参数
        // 2.调用业务
        Result result = userService.login(user);
        // 3.返回结果
        return result;
    }

    // 注册
    @PostMapping("/register")
    public Result register(@Validated @RequestBody User user) {
        // 1.接收参数
        // 2.调用业务
        Result result = userService.register(user);
        // 3.返回结果
        return result;
    }

    // 登出
    @PostMapping("/logout")
    public Result logout(HttpServletRequest request) {
        // 1.接收参数 从请求头中提取Token（格式：Bearer {token}）
        String authHeader = request.getHeader("Authorization");
        String token = authHeader.substring(7);
        // 2.调用业务
        Result result = userService.logout(token);
        // 3.返回结果
        return result;
    }

    // 修改密码
    @PutMapping("/updatePassword")
    public Result updatePassword(@RequestBody User user) {
        // 1.接收参数
        // 2.调用业务
        Result result = userService.updatePassword(user);
        // 3.返回结果
        return result;
    }

    // 修改个人信息，用户名、头像、简介
    @PostMapping("/updateInfo")
    public Result updateInfo(@ModelAttribute User user, @RequestParam(value = "imageFile", required = false) MultipartFile imageFile) {
        // 1.接收参数
        System.out.println("888888888888888：" + user.getId());
        // 2.调用业务
        Result result = userService.updateInfo(user, imageFile);
        // 3.返回结果
        return result;
    }

    // 获取个人信息
    @GetMapping("/getInfo/{id}")
    public Result getInfo(@PathVariable Long id) {
        // 1.接收参数
        // 2.调用业务
        Result result = userService.getInfo(id);
        // 3.返回结果
        return result;
    }


    // 获取当前登录用户信息
    @GetMapping("/getInfo/current")
    public Result getCurrentUserInfo(HttpServletRequest request) {
        // 1. 接收参数，从请求属性提取当前登录用户ID
        Long currentUserId = (Long) request.getAttribute("currentUserId");
        // 2. 调用业务
        Result result = userService.getCurrentUserInfo(currentUserId);
        // 3. 返回结果
        return result;
    }

}
