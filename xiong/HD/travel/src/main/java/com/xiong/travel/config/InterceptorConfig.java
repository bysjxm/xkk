package com.xiong.travel.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

/**
 * 拦截器配置类
 */
@Configuration
public class InterceptorConfig implements WebMvcConfigurer {

    @Value("${upload.base-path}")
    private String uploadBasePath;

    @Autowired
    private AuthInterceptor authInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 通用认证拦截器
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/api/**") // 拦截所有以/api开头的请求
                .excludePathPatterns(
                        // 公开接口（无需登录）
                        "/api/user/login", // 登录接口公开
                        "/api/user/register", // 注册接口公开
                        "/api/category/list", // 分类列表查询公开
                        "/api/category/getCategory/*", // 分类详情查询公开
                        "/api/strategy/list", // 攻略列表查询公开
                        "/api/strategy/getHot", // 热门攻略公开
                        "/api/strategy/getStrategy/*", // 详情查询公开
                        "/api/strategy/user/*", // 查询用户攻略
                        "/error"
                );
    }

    // 静态资源映射（让前端能访问/upload/**路径的图片）
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/upload/**")
                .addResourceLocations("file:" + uploadBasePath + File.separator);
    }
}