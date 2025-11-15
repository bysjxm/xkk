package com.xiong.travel.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xiong.travel.common.PageUtils;
import com.xiong.travel.common.Result;
import com.xiong.travel.dto.PageDTO;
import com.xiong.travel.dto.request.CollectionOperateReqDTO;
import com.xiong.travel.entity.Collection;
import com.xiong.travel.entity.TravelStrategy;
import com.xiong.travel.entity.User;
import com.xiong.travel.mapper.CollectionMapper;
import com.xiong.travel.mapper.TravelStrategyMapper;
import com.xiong.travel.mapper.UserMapper;
import com.xiong.travel.service.CollectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CollectionServiceImpl implements CollectionService {

    @Autowired
    private CollectionMapper collectionMapper;

    @Autowired
    private TravelStrategyMapper travelStrategyMapper;

    @Autowired
    private UserMapper userMapper;

    // 收藏攻略：事务保证“添加收藏记录”与“更新攻略收藏数”原子性
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result collectStrategy(CollectionOperateReqDTO collectionReq, Long userId) {
        Long strategyId = collectionReq.getStrategyId();

        // 1. 校验攻略是否存在且状态正常（status=1）
        TravelStrategy strategy = travelStrategyMapper.selectById(strategyId);
        if (strategy == null || strategy.getStatus() != 1) {
            return Result.notFound("攻略不存在或已删除");
        }

        // 2. 防重复收藏（查询用户是否已收藏该攻略）
        LambdaQueryWrapper<Collection> collWrapper = new LambdaQueryWrapper<>();
        collWrapper.eq(Collection::getStrategyId, strategyId)
                .eq(Collection::getUserId, userId);
        Collection existingColl = collectionMapper.selectOne(collWrapper);
        if (existingColl != null) {
            return Result.error("已收藏该攻略，无需重复操作");
        }

        // 3. 新增收藏记录
        Collection newColl = new Collection();
        newColl.setStrategyId(strategyId);
        newColl.setUserId(userId);
        int insertResult = collectionMapper.insert(newColl);
        if (insertResult <= 0) {
            return Result.error("收藏失败，请稍后再试");
        }

        // 4. 更新攻略表的收藏数（原收藏数+1）
        int newCollectCount = strategy.getCollectCount() + 1;
        TravelStrategy updateStrategy = new TravelStrategy();
        updateStrategy.setId(strategyId);
        updateStrategy.setCollectCount(newCollectCount);
        travelStrategyMapper.updateById(updateStrategy);

        // 5. 返回结果（含更新后的收藏数）
        Map<String, Object> data = new HashMap<>();
        data.put("collectCount", newCollectCount);
        return Result.success("收藏成功", data);
    }

    // 取消收藏：事务保证“删除收藏记录”与“更新攻略收藏数”原子性
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result cancelCollectStrategy(CollectionOperateReqDTO collectionReq, Long userId) {
        Long strategyId = collectionReq.getStrategyId();

        // 1. 校验攻略是否存在且状态正常
        TravelStrategy strategy = travelStrategyMapper.selectById(strategyId);
        if (strategy == null || strategy.getStatus() != 1) {
            return Result.notFound("攻略不存在或已删除");
        }

        // 2. 查询用户是否已收藏该攻略（未收藏则无法取消）
        LambdaQueryWrapper<Collection> collWrapper = new LambdaQueryWrapper<>();
        collWrapper.eq(Collection::getStrategyId, strategyId)
                .eq(Collection::getUserId, userId);
        Collection existingColl = collectionMapper.selectOne(collWrapper);
        if (existingColl == null) {
            return Result.error("未收藏该攻略，无法取消");
        }

        // 3. 删除收藏记录
        int deleteResult = collectionMapper.deleteById(existingColl.getId());
        if (deleteResult <= 0) {
            return Result.error("取消收藏失败，请稍后再试");
        }

        // 4. 更新攻略表的收藏数（原收藏数-1，确保不小于0）
        int newCollectCount = Math.max(strategy.getCollectCount() - 1, 0);
        TravelStrategy updateStrategy = new TravelStrategy();
        updateStrategy.setId(strategyId);
        updateStrategy.setCollectCount(newCollectCount);
        travelStrategyMapper.updateById(updateStrategy);

        // 5. 返回结果（含更新后的收藏数）
        Map<String, Object> data = new HashMap<>();
        data.put("collectCount", newCollectCount);
        return Result.success("取消收藏成功", data);
    }

    // 检查收藏状态：查询用户是否已收藏
    @Override
    public Result checkCollectStatus(Long strategyId, Long userId) {
        // 1. 校验参数非空
        if (strategyId == null || userId == null) {
            return Result.paramError("攻略ID或用户ID不能为空");
        }

        // 2. 校验攻略是否存在且状态正常
        TravelStrategy strategy = travelStrategyMapper.selectById(strategyId);
        if (strategy == null || strategy.getStatus() != 1) {
            return Result.notFound("攻略不存在或已删除");
        }

        // 3. 查询收藏记录
        LambdaQueryWrapper<Collection> collWrapper = new LambdaQueryWrapper<>();
        collWrapper.eq(Collection::getStrategyId, strategyId)
                .eq(Collection::getUserId, userId);
        Collection existingColl = collectionMapper.selectOne(collWrapper);

        // 4. 返回收藏状态
        Map<String, Boolean> data = new HashMap<>();
        data.put("isCollected", existingColl != null);
        return Result.success("查询收藏状态成功", data);
    }

    // 获取用户收藏的攻略列表：关联攻略表+用户表，补充作者信息
    @Override
    public Result getUserCollectedStrategies(PageDTO pageDTO, Long userId) {
        // 1. 校验用户ID非空
        if (userId == null) {
            return Result.paramError("用户ID不能为空");
        }
        // 2. 构建分页对象（复用PageUtils工具类）
        Page<Collection> collPage = PageUtils.createPage(pageDTO.getPageNum(), pageDTO.getPageSize());
        // 3. 查询用户收藏的记录（按收藏时间降序，最新收藏在前）
        LambdaQueryWrapper<Collection> collWrapper = new LambdaQueryWrapper<>();
        collWrapper.eq(Collection::getUserId, userId)
                .orderByDesc(Collection::getCreateTime);
        IPage<Collection> collectedPageResult = collectionMapper.selectPage(collPage, collWrapper);
        // 4. 提取攻略ID，批量查询正常状态的攻略（避免N+1查询问题）
        if (collectedPageResult.getRecords().isEmpty()) {
            // 无收藏记录，返回空列表
            return Result.success("查询成功", PageUtils.wrapPageResult(collectedPageResult.setRecords(null)));
        }
        // 提取攻略ID（去重，避免重复收藏记录导致重复查询）
        List<Long> strategyIds = collectedPageResult.getRecords().stream()
                .map(Collection::getStrategyId)
                .distinct()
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

        // 5. 封装分页结果（替换收藏记录为攻略信息）
        IPage<TravelStrategy> strategyPage = new Page<>();
        strategyPage.setTotal(collectedPageResult.getTotal()); // 总记录数不变
        strategyPage.setPages(collectedPageResult.getPages()); // 总页数不变
        strategyPage.setCurrent(collectedPageResult.getCurrent()); // 当前页码不变
        strategyPage.setSize(collectedPageResult.getSize()); // 每页条数不变
        strategyPage.setRecords(strategyList); // 替换为带作者信息的攻略列表
        return Result.success("查询用户收藏攻略成功", PageUtils.wrapPageResult(strategyPage));
    }

}