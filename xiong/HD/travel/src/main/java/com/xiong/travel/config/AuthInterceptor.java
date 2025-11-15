package com.xiong.travel.config;

import com.xiong.travel.common.Result;
import com.xiong.travel.util.RedisUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xiong.travel.util.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.List;

/**
 * 通用认证拦截器，验证用户登录状态
 */

@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private RedisUtils redisUtils;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        response.setContentType("application/json;charset=UTF-8");

        // 获取请求路径
        String requestURI = request.getRequestURI();

        // 定义可选登录的接口（这些接口即使未登录也能访问，但会尝试提取用户信息）
        List<String> optionalAuthPaths = Arrays.asList(
                "/api/user/home/me",
                "/api/comment/list"
                // 可以在这里添加其他可选登录接口
        );

        // 检查是否是可选登录接口
        boolean isOptionalAuth = optionalAuthPaths.stream()
                .anyMatch(path -> requestURI.startsWith(path));

        // 获取Token
        String authHeader = request.getHeader("Authorization");

        // 如果没有Authorization头
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            if (isOptionalAuth) {
                // 对于可选登录接口，设置用户信息为null并继续执行
                request.setAttribute("currentUsername", null);
                request.setAttribute("currentUserId", null);
                return true;
            } else {
                // 对于强制登录接口，返回未登录错误
                Result result = Result.unauthorized("请先登录（未获取到Token）");
                response.getWriter().write(new ObjectMapper().writeValueAsString(result));
                return false;
            }
        }

        // 提取并验证Token
        String token = authHeader.substring(7);

        // 检查Token是否在黑名单
        if (redisUtils.isInBlacklist(token)) {
            if (isOptionalAuth) {
                request.setAttribute("currentUsername", null);
                request.setAttribute("currentUserId", null);
                return true;
            } else {
                Result result = Result.unauthorized("Token已失效");
                response.getWriter().write(new ObjectMapper().writeValueAsString(result));
                return false;
            }
        }

        try {
            jwtUtils.validateToken(token);
            // 存储用户信息到请求属性
            String username = jwtUtils.getUsernameFromToken(token);
            Long userId = jwtUtils.getUserIdFromToken(token);

            request.setAttribute("currentUsername", username);
            request.setAttribute("currentUserId", userId);

            return true;
        } catch (RuntimeException e) {
            if (isOptionalAuth) {
                // 对于可选登录接口，Token验证失败也继续执行
                request.setAttribute("currentUsername", null);
                request.setAttribute("currentUserId", null);
                return true;
            } else {
                // 对于强制登录接口，返回Token错误
                Result result = Result.unauthorized(e.getMessage());
                response.getWriter().write(new ObjectMapper().writeValueAsString(result));
                return false;
            }
        }
    }
}