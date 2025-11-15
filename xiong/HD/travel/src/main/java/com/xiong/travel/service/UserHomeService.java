package com.xiong.travel.service;

import com.xiong.travel.common.Result;
import com.xiong.travel.dto.UserHomeQueryDTO;
import org.springframework.web.multipart.MultipartFile;

public interface UserHomeService {

    // 获取个人主页数据（支持他人访问）
    Result getUserHomeData(UserHomeQueryDTO queryDTO, Long currentUserId);

    // 背景图上传+数据库更新
    Result uploadAndUpdateBackground(MultipartFile file, Long currentUserId);
}