package com.xiong.travel.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xiong.travel.common.PageUtils;
import com.xiong.travel.common.Result;
import com.xiong.travel.dto.PageDTO;
import com.xiong.travel.dto.request.FollowOperateReqDTO;
import com.xiong.travel.entity.Follow;
import com.xiong.travel.entity.User;
import com.xiong.travel.mapper.FollowMapper;
import com.xiong.travel.mapper.UserMapper;
import com.xiong.travel.service.FollowService;
import com.xiong.travel.vo.UserRelationVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class FollowServiceImpl implements FollowService {

    @Autowired
    private FollowMapper followMapper;

    @Autowired
    private UserMapper userMapper;

    // 关注用户：事务保证关注记录新增成功
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result followUser(FollowOperateReqDTO followReq, Long currentUserId) {
        Long targetUserId = followReq.getTargetUserId();

        // 1. 校验：不能关注自己
        if (currentUserId.equals(targetUserId)) {
            return Result.error("不能关注自己");
        }

        // 2. 校验：目标用户是否存在且状态正常
        User targetUser = userMapper.selectById(targetUserId);
        if (targetUser == null || targetUser.getStatus() != 1) {
            return Result.notFound("目标用户不存在或已被封禁");
        }

        // 3. 防重复关注：查询是否已关注
        LambdaQueryWrapper<Follow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Follow::getFromUserId, currentUserId)
                .eq(Follow::getToUserId, targetUserId);
        if (followMapper.selectCount(wrapper) > 0) {
            return Result.error("已关注该用户，无需重复操作");
        }

        // 4. 新增关注记录
        Follow follow = new Follow();
        follow.setFromUserId(currentUserId);
        follow.setToUserId(targetUserId);
        int insertResult = followMapper.insert(follow);
        if (insertResult <= 0) {
            return Result.error("关注失败，请稍后再试");
        }

        // 5. 统计更新后的关注数和粉丝数
        Integer followCount = (Integer) countFollow(currentUserId).getData();
        Integer fanCount = (Integer) countFan(targetUserId).getData();
        Map<String, Object> data = new HashMap<>();
        data.put("followCount", followCount);
        data.put("fanCount", fanCount);
        return Result.success("关注成功", data);
    }

    // 取消关注用户
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result cancelFollowUser(FollowOperateReqDTO followReq, Long currentUserId) {
        Long targetUserId = followReq.getTargetUserId();

        // 1. 校验：是否已关注该用户
        LambdaQueryWrapper<Follow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Follow::getFromUserId, currentUserId)
                .eq(Follow::getToUserId, targetUserId);
        Follow follow = followMapper.selectOne(wrapper);
        if (follow == null) {
            return Result.error("未关注该用户，无法取消");
        }

        // 2. 删除关注记录
        int deleteResult = followMapper.deleteById(follow.getId());
        if (deleteResult <= 0) {
            return Result.error("取消关注失败，请稍后再试");
        }

        // 3. 统计更新后的关注数和粉丝数
        Integer followCount = (Integer) countFollow(currentUserId).getData();
        Integer fanCount = (Integer) countFan(targetUserId).getData();
        Map<String, Object> data = new HashMap<>();
        data.put("followCount", followCount);
        data.put("fanCount", fanCount);
        return Result.success("取消关注成功", data);
    }

    // 统计关注数：当前用户关注了多少人
    @Override
    public Result countFollow(Long userId) {
        LambdaQueryWrapper<Follow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Follow::getFromUserId, userId);
        Integer count = Math.toIntExact(followMapper.selectCount(wrapper));
        return Result.success("查询关注数成功", count);
    }

    // 统计粉丝数：多少人关注当前用户
    @Override
    public Result countFan(Long userId) {
        LambdaQueryWrapper<Follow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Follow::getToUserId, userId);
        Integer count = Math.toIntExact(followMapper.selectCount(wrapper));
        return Result.success("查询粉丝数成功", count);
    }

    // 检查是否已关注
    @Override
    public Result checkFollowStatus(Long currentUserId, Long targetUserId) {
        if (currentUserId == null) {
            return Result.success("查询关注状态成功", false); // 未登录用户默认未关注
        }
        LambdaQueryWrapper<Follow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Follow::getFromUserId, currentUserId)
                .eq(Follow::getToUserId, targetUserId);
        Boolean isFollowed = followMapper.selectCount(wrapper) > 0;
        return Result.success("查询关注状态成功", isFollowed);
    }

    // 检查是否互相关注
    private Boolean checkMutualFollow(Long userId1, Long userId2) {
        if (userId1 == null || userId2 == null) {
            return false;
        }

        // 检查用户1是否关注用户2
        LambdaQueryWrapper<Follow> wrapper1 = new LambdaQueryWrapper<>();
        wrapper1.eq(Follow::getFromUserId, userId1)
                .eq(Follow::getToUserId, userId2);
        Boolean user1FollowsUser2 = followMapper.selectCount(wrapper1) > 0;

        // 检查用户2是否关注用户1
        LambdaQueryWrapper<Follow> wrapper2 = new LambdaQueryWrapper<>();
        wrapper2.eq(Follow::getFromUserId, userId2)
                .eq(Follow::getToUserId, userId1);
        Boolean user2FollowsUser1 = followMapper.selectCount(wrapper2) > 0;

        return user1FollowsUser2 && user2FollowsUser1;
    }

    // 获取关注列表
    @Override
    public Result getFollowList(Long userId, Long currentUserId, PageDTO pageDTO) {
        // 1. 校验目标用户是否存在
        User targetUser = userMapper.selectById(userId);
        if (targetUser == null || targetUser.getStatus() != 1) {
            return Result.notFound("目标用户不存在或已被封禁");
        }

        // 2. 分页查询目标用户的关注记录（按关注时间降序）
        Page<Follow> followPage = PageUtils.createPage(pageDTO.getPageNum(), pageDTO.getPageSize());
        LambdaQueryWrapper<Follow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Follow::getFromUserId, userId) // from_user_id=目标用户ID（关注者是目标用户）
                .orderByDesc(Follow::getCreateTime);
        IPage<Follow> followIPage = followMapper.selectPage(followPage, wrapper);

        // 3. 如果关注记录为空，直接返回空列表
        if (followIPage.getRecords().isEmpty()) {
            return Result.success("获取关注列表成功", PageUtils.wrapPageResult(followIPage));
        }

        // 4. 提取被关注用户ID，批量查询用户信息（避免N+1查询）
        List<Long> followedUserIds = followIPage.getRecords().stream()
                .map(Follow::getToUserId)
                .distinct()
                .collect(Collectors.toList());

        // 确保列表不为空
        if (followedUserIds.isEmpty()) {
            return Result.success("获取关注列表成功", PageUtils.wrapPageResult(followIPage));
        }

        Map<Long, User> followedUserMap = userMapper.selectBatchIds(followedUserIds).stream()
                .collect(Collectors.toMap(User::getId, user -> user));

        // 5. 转换为VO（设置操作按钮状态：当前登录用户是否已关注该被关注用户）
        List<UserRelationVO> voList = followIPage.getRecords().stream().map(follow -> {
            User followedUser = followedUserMap.get(follow.getToUserId());
            if (followedUser == null) return null; // 过滤已删除的用户

            UserRelationVO vo = new UserRelationVO();
            vo.setUserId(followedUser.getId());
            vo.setUsername(followedUser.getUsername());
            vo.setAvatar(followedUser.getAvatar());
            vo.setFollowTime(follow.getCreateTime());

            // 设置操作按钮状态：检查互相关注关系
            if (currentUserId != null) {
                // 检查是否互相关注
                Boolean isMutualFollow = checkMutualFollow(currentUserId, followedUser.getId());
                if (isMutualFollow) {
                    vo.setOperateBtnStatus("mutual"); // 互相关注
                } else {
                    Boolean isFollowed = (Boolean) checkFollowStatus(currentUserId, followedUser.getId()).getData();
                    vo.setOperateBtnStatus(isFollowed ? "followed" : "follow");
                }
            } else {
                vo.setOperateBtnStatus("follow"); // 未登录默认显示"关注"
            }
            return vo;
        }).filter(vo -> vo != null).collect(Collectors.toList());

        // 6. 封装分页结果
        IPage<UserRelationVO> voIPage = new Page<>();
        voIPage.setTotal(followIPage.getTotal());
        voIPage.setPages(followIPage.getPages());
        voIPage.setCurrent(followIPage.getCurrent());
        voIPage.setSize(followIPage.getSize());
        voIPage.setRecords(voList);

        return Result.success("获取关注列表成功", PageUtils.wrapPageResult(voIPage));
    }

    // 获取粉丝列表
    @Override
    public Result getFanList(Long userId, Long currentUserId, PageDTO pageDTO) {
        // 1. 校验目标用户是否存在
        User targetUser = userMapper.selectById(userId);
        if (targetUser == null || targetUser.getStatus() != 1) {
            return Result.notFound("目标用户不存在或已被封禁");
        }

        // 2. 分页查询目标用户的粉丝记录（按关注时间降序）
        Page<Follow> fanPage = PageUtils.createPage(pageDTO.getPageNum(), pageDTO.getPageSize());
        LambdaQueryWrapper<Follow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Follow::getToUserId, userId) // to_user_id=目标用户ID（被关注者是目标用户）
                .orderByDesc(Follow::getCreateTime);
        IPage<Follow> fanIPage = followMapper.selectPage(fanPage, wrapper);

        // 3. 如果粉丝记录为空，直接返回空列表
        if (fanIPage.getRecords().isEmpty()) {
            return Result.success("获取粉丝列表成功", PageUtils.wrapPageResult(fanIPage));
        }

        // 4. 提取粉丝用户ID，批量查询用户信息
        List<Long> fanUserIds = fanIPage.getRecords().stream()
                .map(Follow::getFromUserId)
                .distinct()
                .collect(Collectors.toList());

        // 确保列表不为空
        if (fanUserIds.isEmpty()) {
            return Result.success("获取粉丝列表成功", PageUtils.wrapPageResult(fanIPage));
        }

        Map<Long, User> fanUserMap = userMapper.selectBatchIds(fanUserIds).stream()
                .collect(Collectors.toMap(User::getId, user -> user));

        // 5. 转换为VO（设置操作按钮状态：检查互相关注关系）
        List<UserRelationVO> voList = fanIPage.getRecords().stream().map(follow -> {
            User fanUser = fanUserMap.get(follow.getFromUserId());
            if (fanUser == null) return null; // 过滤已删除的用户

            UserRelationVO vo = new UserRelationVO();
            vo.setUserId(fanUser.getId());
            vo.setUsername(fanUser.getUsername());
            vo.setAvatar(fanUser.getAvatar());

            // 设置操作按钮状态：检查互相关注关系
            if (currentUserId != null) {
                // 检查是否互相关注
                Boolean isMutualFollow = checkMutualFollow(currentUserId, fanUser.getId());
                if (isMutualFollow) {
                    vo.setOperateBtnStatus("mutual"); // 互相关注
                } else {
                    Boolean isFollowed = (Boolean) checkFollowStatus(currentUserId, fanUser.getId()).getData();
                    vo.setOperateBtnStatus(isFollowed ? "followed" : "follow");
                }
            } else {
                vo.setOperateBtnStatus("follow"); // 未登录默认显示"关注"
            }
            return vo;
        }).filter(vo -> vo != null).collect(Collectors.toList());

        // 6. 封装分页结果
        IPage<UserRelationVO> voIPage = new Page<>();
        voIPage.setTotal(fanIPage.getTotal());
        voIPage.setPages(fanIPage.getPages());
        voIPage.setCurrent(fanIPage.getCurrent());
        voIPage.setSize(fanIPage.getSize());
        voIPage.setRecords(voList);

        return Result.success("获取粉丝列表成功", PageUtils.wrapPageResult(voIPage));
    }
}