package com.xiong.travel.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xiong.travel.common.Result;
import com.xiong.travel.entity.User;
import com.xiong.travel.mapper.UserMapper;
import com.xiong.travel.service.UserService;
import com.xiong.travel.util.FileUploadUtils;
import com.xiong.travel.util.JwtUtils;
import com.xiong.travel.util.PasswordUtils;
import com.xiong.travel.util.RedisUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordUtils passwordUtils;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private FileUploadUtils fileUploadUtils;


    // 常量定义（统一管理）
    private static final String PRODUCT_IMAGE_DIR = "avatar"; // 头像存储子目录

    // 登录
    @Override
    public Result login(User user){

        // 1.校验用户名和密码非空和长度效验已在实体层用注解处理

        // 2.效验用户名和密码是否正确
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername,user.getUsername());
        User user1 = userMapper.selectOne(wrapper);
        if (user1 == null){
            return Result.error("用户名或密码错误");
        }

        if (!passwordUtils.verifyPassword(user.getPassword(),user1.getPassword())){
            return Result.error("用户名或密码错误");
        }

        // 3.效验用户状态是否正常
        if (user1.getStatus() != 1){
            return Result.error("账号已被封禁");
        }

        // 4.生成token并返回
        String token = jwtUtils.generateUserToken(user1.getUsername(),user1.getId());
        Map<String,Object> data = new HashMap<>();
        data.put("token",token);
        data.put("userId",user1.getId());
        data.put("username",user1.getUsername());
        data.put("avatar",user1.getAvatar());
        data.put("backgroundImage",user1.getBackgroundImage());
        data.put("introduction",user1.getIntroduction());
        data.put("status",user1.getStatus());

        return Result.success("登录成功",data);

    }

    // 注册
    public Result register(User user){

        // 1.校验用户名和密码非空和长度效验已在实体层用注解处理

        // 2.效验用户名唯一性
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername,user.getUsername());
        long user1 = userMapper.selectCount(wrapper);
        if (user1 > 0){
            return Result.error("用户名已存在");
        }

        // 3.加密密码
        String password = passwordUtils.encryptPassword(user.getPassword());
        user.setPassword(password);

        // 4.数据库表已设置默认头像、状态，个人简介可为空

        // 5.执行修改
        int rows = userMapper.insert(user);
        Result result = rows > 0 ? Result.success("注册成功") : Result.error("注册失败");
        return result;
    }

    // 登出
    public Result logout(String token){
        // 1. 先验证Token有效性（无效Token无需处理）
        jwtUtils.validateToken(token);

        // 2. 计算Token剩余有效期（秒）
        long remainingExpireTime = jwtUtils.getRemainingExpireTime(token);

        // 3. 将Token加入黑名单（过期时间=剩余有效期）
        redisUtils.addBlacklist(token,remainingExpireTime);

        return Result.success("登出成功");
    }

    // 修改密码
    public Result updatePassword(User user){
        if (user.getId() == null){
            return Result.error("用户id不能为空");
        }

        // 密码不能为空
        if (user.getPassword() == null || user.getPassword().trim().isEmpty()){
            return Result.error("密码不能为空");
        }

        // 加密密码
        String password = passwordUtils.encryptPassword(user.getPassword());
        user.setPassword(password);

        // 更新数据库
        int rows = userMapper.updateById(user);
        Result result = rows > 0 ? Result.success("修改成功") : Result.error("修改失败");
        return result;
    }

    // 修改个人信息，用户名、头像、简介
    public Result updateInfo(User user, MultipartFile imageFile){

        if (user.getId() == null){
            return Result.error("用户id不能为空");
        }

        // 查询数据库中当前用户信息
        User user2 = userMapper.selectById(user.getId());
        if (user2 == null) {
            return Result.error("用户不存在");
        }

        // 1. 效验用户名唯一性
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername,user.getUsername());
        wrapper.ne(User::getId,user.getId());//排除自己
        long user1 = userMapper.selectCount(wrapper);
        if (user1 > 0){
            return Result.error("用户名已存在");
        }

        // 2.头像更新
        if (imageFile != null && !imageFile.isEmpty()) {
            // 上传新图片并更新路径
            String newImagePath = fileUploadUtils.uploadFile(imageFile, PRODUCT_IMAGE_DIR);
            user.setAvatar(newImagePath);
        } else {
            // 未传新图，保持原有图片（避免覆盖）
            user.setAvatar(user2.getAvatar());
        }

        // 3.简介更新
        if (user.getIntroduction() != null && !user.getIntroduction().trim().isEmpty()) {
            // 如果用户传了新简介，使用新简介（并去除首尾空格）
            user.setIntroduction(user.getIntroduction().trim());
        } else {
            // 如果用户没传新简介或传了空值，保持原有简介
            user.setIntroduction(user2.getIntroduction());
        }

        // 2. 更新数据库
        int rows = userMapper.updateById(user);
        Result result = rows > 0 ? Result.success("修改成功") : Result.error("修改失败");
        return result;
    }

    // 获取个人信息
    public Result getInfo(Long id){

        if (id == null){
            return Result.error("用户id不能为空");
        }

        User user = userMapper.selectById(id);
        if (user == null){
            return Result.error("用户不存在");
        }

        // 密码不返回
        user.setPassword("不给你看");

        return Result.success("获取成功",user);

    }


    // 获取当前登录用户信息
    @Override
    public Result getCurrentUserInfo(Long currentUserId) {
        // 1. 校验用户ID非空（防止未登录状态访问，实际AuthInterceptor已拦截）
        if (currentUserId == null) {
            return Result.unauthorized("请先登录");
        }

        // 2. 查询用户信息
        User user = userMapper.selectById(currentUserId);
        if (user == null) {
            return Result.notFound("当前用户不存在或已被删除");
        }

        // 3. 校验用户状态（正常状态才能返回信息）
        if (user.getStatus() != 1) {
            return Result.forbidden("账号已被封禁，无法访问");
        }

        // 4. 隐藏敏感字段（密码不返回给前端）
        user.setPassword("不给你看");

        // 5. 返回结果（包含用户完整信息）
        return Result.success("获取当前用户信息成功", user);
    }
}
