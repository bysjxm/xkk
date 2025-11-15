package com.xiong.travel.service;

import com.xiong.travel.common.Result;
import com.xiong.travel.entity.User;
import org.springframework.web.multipart.MultipartFile;

public interface UserService {

    // 登录
    Result login(User user);

    // 注册
    Result register(User user);

    // 登出
    Result logout(String token);

    // 修改密码
    Result updatePassword(User user);

    // 修改个人信息
    Result updateInfo(User user, MultipartFile imageFile);

    // 获取个人信息
    Result getInfo(Long id);

    // 获取当前登录用户信息
    Result getCurrentUserInfo(Long currentUserId);

}
