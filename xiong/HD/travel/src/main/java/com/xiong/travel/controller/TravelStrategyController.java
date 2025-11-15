package com.xiong.travel.controller;

import com.xiong.travel.common.Result;
import com.xiong.travel.dto.PageDTO;
import com.xiong.travel.dto.StrategyPageQueryDTO;
import com.xiong.travel.dto.request.StrategyReqDTO;
import com.xiong.travel.service.TravelStrategyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/strategy")
public class TravelStrategyController {

    @Autowired
    private TravelStrategyService travelStrategyService;

    // 创建攻略（集成封面图上传）
    @PostMapping("/createStrategy")
    public Result createStrategy(@ModelAttribute StrategyReqDTO strategyReq, @RequestParam(value = "coverFile", required = false) MultipartFile coverFile, HttpServletRequest request) {
        // 1.接收参数，从请求属性中获取当前用户ID（AuthInterceptor已存入）
        Long userId = (Long) request.getAttribute("currentUserId");
        // 2.调用业务
        Result result = travelStrategyService.createStrategy(strategyReq, userId, coverFile);
        // 3.返回结果
        return result;
    }

    // 更新攻略（集成封面图上传）
    @PutMapping("/updateStrategy")
    public Result updateStrategy(@ModelAttribute StrategyReqDTO strategyReq,@RequestParam(value = "coverFile", required = false) MultipartFile coverFile, HttpServletRequest request) {
        // 1.接收参数，从请求属性中获取当前用户ID（AuthInterceptor已存入）
        Long userId = (Long) request.getAttribute("currentUserId");
        // 2.调用业务
        Result result = travelStrategyService.updateStrategy(strategyReq, userId, coverFile);
        // 3.返回结果
        return result;
    }

    // 获取攻略详情
    @GetMapping("/getStrategy/{strategyId}")
    public Result getStrategyDetail(@PathVariable Long strategyId) {
        // 1.接收参数
        // 2.调用业务
        Result result = travelStrategyService.getStrategyDetail(strategyId);
        // 3.返回结果
        return result;
    }

    // 删除攻略（需登录，仅作者可删）
    @DeleteMapping("/deleteStrategy/{strategyId}")
    public Result deleteStrategy(@PathVariable Long strategyId, HttpServletRequest request) {
        // 1.接收参数，从请求属性中获取当前用户ID（AuthInterceptor已存入）
        Long userId = (Long) request.getAttribute("currentUserId");
        // 2.调用业务
        Result result = travelStrategyService.deleteStrategy(strategyId, userId);
        // 3.返回结果
        return result;
    }

    // 分页查询攻略（公开接口）
    @GetMapping("/list")
    public Result getStrategyPage(StrategyPageQueryDTO strategyDTO) {
        // 1.接收参数
        // 2.调用业务
        Result result = travelStrategyService.getStrategyPage(strategyDTO);
        // 3.返回结果
        return result;
    }

    // 查询用户发布的攻略（公开接口，需传userId）
    @GetMapping("/user/{userId}")
    public Result getUserStrategies(@PathVariable Long userId, PageDTO pageDTO) {
        // 1.接收参数
        // 2.调用业务
        Result result = travelStrategyService.getUserStrategies(userId, pageDTO);
        // 3.返回结果
        return result;
    }

    // 获取热门攻略（公开接口）
    @GetMapping("/getHot")
    public Result getHotStrategies(@RequestParam(required = false) Integer limit) {
        // 1.接收参数
        // 2.调用业务
        Result result = travelStrategyService.getHotStrategies(limit);
        // 3.返回结果
        return result;
    }

    // 获取关注的人的攻略列表（分页）
    @GetMapping("/followed")
    public Result getFollowedStrategies(PageDTO pageDTO, HttpServletRequest request) {
        // 1.接收参数，从请求属性中获取当前用户ID（AuthInterceptor已存入）
        Long userId = (Long) request.getAttribute("currentUserId");
        // 2.调用业务
        Result result = travelStrategyService.getFollowedStrategies(pageDTO, userId);
        // 3.返回结果
        return result;
    }
}