package com.xiong.travel.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xiong.travel.common.PageUtils;
import com.xiong.travel.common.Result;
import com.xiong.travel.dto.PageDTO;
import com.xiong.travel.dto.UserHomeQueryDTO;
import com.xiong.travel.entity.Follow;
import com.xiong.travel.mapper.*;
import com.xiong.travel.service.*;
import com.xiong.travel.util.FileUploadUtils;
import com.xiong.travel.vo.UserHomeVO;
import com.xiong.travel.entity.TravelStrategy;
import com.xiong.travel.entity.User;
import com.xiong.travel.entity.Like;
import com.xiong.travel.entity.Collection;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class UserHomeServiceImpl implements UserHomeService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private TravelStrategyMapper strategyMapper;

    @Autowired
    private FollowMapper followMapper;

    @Autowired
    private LikeMapper likeMapper;

    @Autowired
    private CollectionMapper collectionMapper;

    @Autowired
    private FollowService followService;

    @Autowired
    private LikeService likeService;

    @Autowired
    private CollectionService collectionService;

    @Autowired
    private TravelStrategyService travelStrategyService;

    @Autowired
    private FileUploadUtils fileUploadUtils;

    // 背景图存储子目录
    private static final String BACKGROUND_IMAGE_DIR = "background";

    // 聚合个人主页所有数据
    @Override
    public Result getUserHomeData(UserHomeQueryDTO queryDTO, Long currentUserId) {
        Long targetUserId = queryDTO.getTargetUserId();
        // 1. 校验：目标用户是否存在且状态正常
        User targetUser = userMapper.selectById(targetUserId);
        if (targetUser == null || targetUser.getStatus() != 1) {
            return Result.notFound("用户不存在或已被封禁");
        }

        // 2. 组装用户基础信息（上半部分）
        UserHomeVO homeVO = new UserHomeVO();
        homeVO.setUserId(targetUser.getId());
        homeVO.setUsername(targetUser.getUsername());
        homeVO.setAvatar(targetUser.getAvatar());
        homeVO.setBackgroundImage(targetUser.getBackgroundImage());
        homeVO.setIntroduction(targetUser.getIntroduction());

        // 3. 统计关注数、粉丝数
        Result followCountResult = followService.countFollow(targetUserId);
        Result fanCountResult = followService.countFan(targetUserId);
        homeVO.setFollowCount((Integer) followCountResult.getData());
        homeVO.setFanCount((Integer) fanCountResult.getData());

        // 4. 统计攻略总点赞数
        Integer totalLikeCount = strategyMapper.sumUserStrategyLikeCount(targetUserId);
        homeVO.setTotalLikeCount(totalLikeCount == null ? 0 : totalLikeCount);

        // 5. 设置当前用户是否关注目标用户的状态
//        Result followStatusResult = followService.checkFollowStatus(currentUserId, targetUserId);
//        homeVO.setIsFollowed((Boolean) followStatusResult.getData());
        if (currentUserId == null) {
            // 未登录用户
            homeVO.setIsFollowed(false);
            homeVO.setFollowStatus("follow"); // 默认显示关注
        }
        else {
            // 检查当前用户是否关注目标用户
            Boolean isFollowed = (Boolean) followService.checkFollowStatus(currentUserId, targetUserId).getData();
            homeVO.setIsFollowed(isFollowed);

            if (isFollowed) {
                // 如果已关注，检查是否互相关注
                Boolean isMutualFollow = checkMutualFollow(currentUserId, targetUserId);
                homeVO.setFollowStatus(isMutualFollow ? "mutual" : "followed");
            }
            else {
                homeVO.setFollowStatus("follow");
            }
        }

        // 6. 统计目标用户的各项数据
        // 6.1 统计目标用户发布的作品数
        LambdaQueryWrapper<TravelStrategy> ownWrapper = new LambdaQueryWrapper<>();
        ownWrapper.eq(TravelStrategy::getUserId, targetUserId)
                .eq(TravelStrategy::getStatus, 1);
        long ownCount = strategyMapper.selectCount(ownWrapper);
        homeVO.setOwnStrategyCount(ownCount);

        // 6.2 统计目标用户对攻略的点赞数
        LambdaQueryWrapper<Like> likeWrapper = new LambdaQueryWrapper<>();
        likeWrapper.eq(Like::getUserId, targetUserId);
        long likeCount = likeMapper.selectCount(likeWrapper);
        homeVO.setLikeStrategyCount(likeCount);

        // 6.3 统计目标用户对攻略的收藏数
        LambdaQueryWrapper<Collection> collectWrapper = new LambdaQueryWrapper<>();
        collectWrapper.eq(Collection::getUserId, targetUserId);
        long collectCount = collectionMapper.selectCount(collectWrapper);
        homeVO.setCollectStrategyCount(collectCount);


        // 7. 组装下半部分：三类分页列表
        // 7.1 自己的攻略作品
        PageDTO ownPageDTO = new PageDTO();
        ownPageDTO.setPageNum(queryDTO.getOwnPageNum());
        ownPageDTO.setPageSize(queryDTO.getOwnPageSize());
        Result ownResult = travelStrategyService.getUserStrategies(targetUserId, ownPageDTO);
        UserHomeVO.PageResult<TravelStrategy> ownPageResult = extractPageResultFromNestedResult(ownResult);
        // 修复：为攻略数据添加作者信息
        enrichStrategyWithAuthorInfo(ownPageResult.getRecords(), targetUser);
        homeVO.setOwnStrategies(ownPageResult);

        // 7.2 点赞的攻略作品
        PageDTO likedPageDTO = new PageDTO();
        likedPageDTO.setPageNum(queryDTO.getLikedPageNum());
        likedPageDTO.setPageSize(queryDTO.getLikedPageSize());
        Result likedResult = likeService.getUserLikedStrategies(likedPageDTO, targetUserId);
        UserHomeVO.PageResult<TravelStrategy> likedPageResult = extractPageResultFromNestedResult(likedResult);
        // 修复：为攻略数据添加作者信息
        enrichStrategyWithAuthorInfo(likedPageResult.getRecords());
        homeVO.setLikedStrategies(likedPageResult);

        // 7.3 收藏的攻略作品
        PageDTO collectedPageDTO = new PageDTO();
        collectedPageDTO.setPageNum(queryDTO.getCollectedPageNum());
        collectedPageDTO.setPageSize(queryDTO.getCollectedPageSize());
        Result collectedResult = collectionService.getUserCollectedStrategies(collectedPageDTO, targetUserId);
        UserHomeVO.PageResult<TravelStrategy> collectedPageResult = extractPageResultFromNestedResult(collectedResult);
        // 修复：为攻略数据添加作者信息
        enrichStrategyWithAuthorInfo(collectedPageResult.getRecords());
        homeVO.setCollectedStrategies(collectedPageResult);

        return Result.success("获取个人主页成功", homeVO);
    }


    // 检查互相关注的方法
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

    /**
     * 为攻略列表添加作者信息（针对自己的攻略）
     */
    private void enrichStrategyWithAuthorInfo(List<TravelStrategy> strategies, User author) {
        if (strategies == null || strategies.isEmpty() || author == null) {
            return;
        }

        for (TravelStrategy strategy : strategies) {
            // 设置作者用户名和头像（兼容StrategyCard组件）
            strategy.setAuthorUsername(author.getUsername());
            strategy.setAuthorAvatar(author.getAvatar());
        }
    }

    /**
     * 为攻略列表添加作者信息（针对点赞和收藏的攻略）
     */
    private void enrichStrategyWithAuthorInfo(List<TravelStrategy> strategies) {
        if (strategies == null || strategies.isEmpty()) {
            return;
        }

        // 提取所有用户ID
        List<Long> userIds = strategies.stream()
                .map(TravelStrategy::getUserId)
                .distinct()
                .collect(Collectors.toList());

        if (userIds.isEmpty()) {
            return;
        }

        // 批量查询用户信息
        List<User> users = userMapper.selectBatchIds(userIds);
        Map<Long, User> userMap = users.stream()
                .collect(Collectors.toMap(User::getId, user -> user));

        // 为每个攻略设置作者信息
        for (TravelStrategy strategy : strategies) {
            User author = userMap.get(strategy.getUserId());
            if (author != null) {
                // 设置作者用户名和头像（兼容StrategyCard组件）
                strategy.setAuthorUsername(author.getUsername());
                strategy.setAuthorAvatar(author.getAvatar());
            }
        }
    }

    // 从嵌套的Result对象中提取PageResult数据
    @SuppressWarnings("unchecked")
    private UserHomeVO.PageResult<TravelStrategy> extractPageResultFromNestedResult(Result result) {
        UserHomeVO.PageResult<TravelStrategy> pageResult = new UserHomeVO.PageResult<>();

        if (result == null || !result.isSuccess() || result.getData() == null) {
            return pageResult;
        }

        // 提取嵌套的Result中的data
        Object data = result.getData();
        if (data instanceof Result) {
            Result nestedResult = (Result) data;
            if (nestedResult.isSuccess() && nestedResult.getData() != null) {
                data = nestedResult.getData();
            } else {
                return pageResult;
            }
        }

        // 现在data应该是PageUtils.PageResult类型
        if (data instanceof PageUtils.PageResult) {
            PageUtils.PageResult<TravelStrategy> utilsPageResult =
                    (PageUtils.PageResult<TravelStrategy>) data;

            pageResult.setTotal(utilsPageResult.getTotal());
            pageResult.setPages(utilsPageResult.getPages());
            pageResult.setCurrent(utilsPageResult.getCurrent());
            pageResult.setSize(utilsPageResult.getSize());
            pageResult.setRecords(utilsPageResult.getRecords());
        }

        return pageResult;
    }

    // 背景图上传+数据库更新（无冗余）
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result uploadAndUpdateBackground(MultipartFile file, Long currentUserId) {
        // 1. 校验用户存在性
        User user = userMapper.selectById(currentUserId);
        if (user == null) {
            return Result.notFound("用户不存在");
        }

        // 2. 校验文件合法性
        if (file == null || file.isEmpty()) {
            return Result.paramError("背景图文件不能为空");
        }

        // 3. 调用工具类上传文件
        String backgroundImageUrl;
        try {
            backgroundImageUrl = fileUploadUtils.uploadFile(file, BACKGROUND_IMAGE_DIR);
        } catch (RuntimeException e) {
            return Result.error("背景图上传失败：" + e.getMessage());
        }

        // 4. 直接更新数据库
        User updateUser = new User();
        updateUser.setId(currentUserId);
        updateUser.setBackgroundImage(backgroundImageUrl);
        int updateResult = userMapper.updateById(updateUser);
        if (updateResult <= 0) {
            return Result.error("背景图更新失败，请稍后再试");
        }

        // 5. 返回结果
        Map<String, String> data = new HashMap<>();
        data.put("backgroundImageUrl", backgroundImageUrl);
        return Result.success("背景图更新成功", data);
    }
}