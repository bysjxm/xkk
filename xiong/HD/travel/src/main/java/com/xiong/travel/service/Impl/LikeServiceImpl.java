package com.xiong.travel.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xiong.travel.common.PageUtils;
import com.xiong.travel.common.Result;
import com.xiong.travel.dto.PageDTO;
import com.xiong.travel.dto.request.LikeOperateReqDTO;
import com.xiong.travel.entity.Like;
import com.xiong.travel.entity.TravelStrategy;
import com.xiong.travel.entity.User;
import com.xiong.travel.mapper.LikeMapper;
import com.xiong.travel.mapper.TravelStrategyMapper;
import com.xiong.travel.mapper.UserMapper;
import com.xiong.travel.service.LikeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class LikeServiceImpl implements LikeService {

    @Autowired
    private LikeMapper likeMapper;

    @Autowired
    private TravelStrategyMapper travelStrategyMapper;

    @Autowired
    private UserMapper userMapper;

    // 点赞攻略：事务保证“添加点赞记录”与“更新攻略点赞数”原子性
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result likeStrategy(LikeOperateReqDTO likeReq, Long userId) {
        Long strategyId = likeReq.getStrategyId();

        // 1. 校验攻略是否存在且状态正常
        TravelStrategy strategy = travelStrategyMapper.selectById(strategyId);
        if (strategy == null || strategy.getStatus() != 1) {
            return Result.notFound("攻略不存在或已删除");
        }

        // 2. 防重复点赞（查询用户是否已点赞该攻略）
        LambdaQueryWrapper<Like> likeWrapper = new LambdaQueryWrapper<>();
        likeWrapper.eq(Like::getStrategyId, strategyId)
                .eq(Like::getUserId, userId);
        Like existingLike = likeMapper.selectOne(likeWrapper);
        if (existingLike != null) {
            return Result.error("已点赞该攻略，无需重复操作");
        }

        // 3. 新增点赞记录
        Like newLike = new Like();
        newLike.setStrategyId(strategyId);
        newLike.setUserId(userId);
        int insertResult = likeMapper.insert(newLike);
        if (insertResult <= 0) {
            return Result.error("点赞失败，请稍后再试");
        }

        // 4. 更新攻略表的点赞数（原点赞数+1）
        int newLikeCount = strategy.getLikeCount() + 1;
        TravelStrategy updateStrategy = new TravelStrategy();
        updateStrategy.setId(strategyId);
        updateStrategy.setLikeCount(newLikeCount);
        travelStrategyMapper.updateById(updateStrategy);

        // 5. 返回结果（含更新后的点赞数）
        Map<String, Object> data = new HashMap<>();
        data.put("likeCount", newLikeCount);
        return Result.success("点赞成功", data);
    }

    // 取消点赞：事务保证“删除点赞记录”与“更新攻略点赞数”原子性
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result cancelLikeStrategy(LikeOperateReqDTO likeReq, Long userId) {
        Long strategyId = likeReq.getStrategyId();

        // 1. 校验攻略是否存在
        TravelStrategy strategy = travelStrategyMapper.selectById(strategyId);
        if (strategy == null || strategy.getStatus() != 1) {
            return Result.notFound("攻略不存在或已删除");
        }

        // 2. 查询用户是否已点赞该攻略（未点赞则无法取消）
        LambdaQueryWrapper<Like> likeWrapper = new LambdaQueryWrapper<>();
        likeWrapper.eq(Like::getStrategyId, strategyId)
                .eq(Like::getUserId, userId);
        Like existingLike = likeMapper.selectOne(likeWrapper);
        if (existingLike == null) {
            return Result.error("未点赞该攻略，无法取消");
        }

        // 3. 删除点赞记录
        int deleteResult = likeMapper.deleteById(existingLike.getId());
        if (deleteResult <= 0) {
            return Result.error("取消点赞失败，请稍后再试");
        }

        // 4. 更新攻略表的点赞数（原点赞数-1，确保不小于0）
        int newLikeCount = Math.max(strategy.getLikeCount() - 1, 0);
        TravelStrategy updateStrategy = new TravelStrategy();
        updateStrategy.setId(strategyId);
        updateStrategy.setLikeCount(newLikeCount);
        travelStrategyMapper.updateById(updateStrategy);

        // 5. 返回结果（含更新后的点赞数）
        Map<String, Object> data = new HashMap<>();
        data.put("likeCount", newLikeCount);
        return Result.success("取消点赞成功", data);
    }

    // 检查点赞状态：查询用户是否已点赞
    @Override
    public Result checkLikeStatus(Long strategyId, Long userId) {
        // 1. 校验参数非空
        if (strategyId == null || userId == null) {
            return Result.paramError("攻略ID或用户ID不能为空");
        }

        // 2. 校验攻略是否存在
        TravelStrategy strategy = travelStrategyMapper.selectById(strategyId);
        if (strategy == null || strategy.getStatus() != 1) {
            return Result.notFound("攻略不存在或已删除");
        }

        // 3. 查询点赞记录
        LambdaQueryWrapper<Like> likeWrapper = new LambdaQueryWrapper<>();
        likeWrapper.eq(Like::getStrategyId, strategyId)
                .eq(Like::getUserId, userId);
        Like existingLike = likeMapper.selectOne(likeWrapper);

        // 4. 返回点赞状态
        Map<String, Boolean> data = new HashMap<>();
        data.put("isLiked", existingLike != null);
        return Result.success("查询点赞状态成功", data);
    }

    // 获取用户点赞的攻略列表：关联攻略表+用户表，补充作者信息
    @Override
    public Result getUserLikedStrategies(PageDTO pageDTO, Long userId) {
        // 1. 校验用户ID非空
        if (userId == null) {
            return Result.paramError("用户ID不能为空");
        }
        // 2. 构建分页对象
        Page<Like> likePage = PageUtils.createPage(pageDTO.getPageNum(), pageDTO.getPageSize());
        // 3. 查询用户点赞的记录（按点赞时间降序，最新点赞在前）
        LambdaQueryWrapper<Like> likeWrapper = new LambdaQueryWrapper<>();
        likeWrapper.eq(Like::getUserId, userId)
                .orderByDesc(Like::getCreateTime);
        IPage<Like> likedPageResult = likeMapper.selectPage(likePage, likeWrapper);
        // 4. 提取攻略ID列表，批量查询攻略信息（仅正常状态的攻略）
        if (likedPageResult.getRecords().isEmpty()) {
            return Result.success("查询成功", PageUtils.wrapPageResult(likedPageResult.setRecords(null)));
        }
        // 提取攻略ID
        List<Long> strategyIds = likedPageResult.getRecords().stream()
                .map(Like::getStrategyId)
                .distinct() // 去重（避免重复点赞记录导致重复查询）
                .collect(Collectors.toList());
        // 批量查询正常状态的攻略
        LambdaQueryWrapper<TravelStrategy> strategyWrapper = new LambdaQueryWrapper<>();
        strategyWrapper.in(TravelStrategy::getId, strategyIds)
                .eq(TravelStrategy::getStatus, 1);
        List<TravelStrategy> strategyList = travelStrategyMapper.selectList(strategyWrapper);

        // 新增：批量查询攻略作者信息
        if (!strategyList.isEmpty()) {
            // 提取所有作者ID
            List<Long> authorIds = strategyList.stream()
                    .map(TravelStrategy::getUserId)
                    .distinct()
                    .collect(Collectors.toList());
            // 批量查询作者信息
            List<User> authors = userMapper.selectBatchIds(authorIds);
            Map<Long, User> authorMap = authors.stream()
                    .collect(Collectors.toMap(User::getId, author -> author));
            // 给每个攻略设置作者用户名和头像
            strategyList.forEach(strategy -> {
                User author = authorMap.get(strategy.getUserId());
                if (author != null) {
                    strategy.setAuthorUsername(author.getUsername());
                    strategy.setAuthorAvatar(author.getAvatar());
                }
            });
        }

        // 5. 封装分页结果
        IPage<TravelStrategy> strategyPage = new Page<>();
        strategyPage.setTotal(likedPageResult.getTotal()); // 总记录数不变
        strategyPage.setPages(likedPageResult.getPages()); // 总页数不变
        strategyPage.setCurrent(likedPageResult.getCurrent()); // 当前页码不变
        strategyPage.setSize(likedPageResult.getSize()); // 每页条数不变
        strategyPage.setRecords(strategyList); // 替换为带作者信息的攻略列表
        return Result.success("查询用户点赞攻略成功", PageUtils.wrapPageResult(strategyPage));
    }
}