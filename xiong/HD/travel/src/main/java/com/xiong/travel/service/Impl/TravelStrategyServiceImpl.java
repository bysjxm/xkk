package com.xiong.travel.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xiong.travel.common.PageUtils;
import com.xiong.travel.common.Result;
import com.xiong.travel.dto.PageDTO;
import com.xiong.travel.dto.StrategyPageQueryDTO;
import com.xiong.travel.dto.request.StrategyReqDTO;
import com.xiong.travel.entity.*;
import com.xiong.travel.mapper.*;
import com.xiong.travel.service.TravelStrategyService;
import com.xiong.travel.util.FileUploadUtils;
import com.xiong.travel.util.RedisUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import com.alibaba.fastjson.JSON;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TravelStrategyServiceImpl implements TravelStrategyService {

    @Autowired
    private TravelStrategyMapper travelStrategyMapper;

    @Autowired
    private StrategyCategoryMapper strategyCategoryMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private FollowMapper followMapper;

    @Autowired
    private FileUploadUtils fileUploadUtils;

    @Autowired
    private RedisUtils redisUtils;

    // 封面图存储子目录
    private static final String COVER_IMAGE_DIR = "strategy";

    // 热门攻略缓存Key前缀
    private static final String HOT_STRATEGY_CACHE_KEY = "hot:strategy:";

    // 热门攻略缓存过期时间（10分钟，平衡实时性和性能）
    private static final long HOT_STRATEGY_CACHE_EXPIRE = 10;

    // 创建攻略（事务保证：攻略创建与分类关联同时成功/失败）
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result createStrategy(StrategyReqDTO strategyReq, Long userId, MultipartFile coverFile) {
        // 1. 校验用户是否存在
        User user = userMapper.selectById(userId);
        if (user == null) {
            return Result.error("创建失败：用户不存在");
        }

        if (coverFile == null || coverFile.isEmpty()) {
            return Result.paramError("封面图片不能为空");
        }

        // 上传封面图，获取URL
        String coverImageUrl;
        coverImageUrl = fileUploadUtils.uploadFile(coverFile, COVER_IMAGE_DIR);

        // 2. 构建TravelStrategy实体
        TravelStrategy strategy = new TravelStrategy();
        BeanUtils.copyProperties(strategyReq, strategy);
        strategy.setUserId(userId);
        strategy.setCoverImage(coverImageUrl);  // 赋值上传后的URL
        // 默认值：状态正常、统计数为0
        strategy.setStatus(1);
        strategy.setViewCount(0);
        strategy.setLikeCount(0);
        strategy.setCollectCount(0);
        strategy.setCommentCount(0);

        // 3. 插入攻略主表
        int insertResult = travelStrategyMapper.insert(strategy);
        if (insertResult <= 0) {
            return Result.error("创建攻略失败");
        }

        // 4. 插入攻略-分类关联表（批量）
        List<Integer> categoryIds = strategyReq.getCategoryIds();
        List<StrategyCategory> strategyCategories = categoryIds.stream().map(categoryId -> {
            StrategyCategory sc = new StrategyCategory();
            sc.setStrategyId(strategy.getId());
            sc.setCategoryId(categoryId);
            return sc;
        }).collect(Collectors.toList());

        strategyCategories.forEach(sc -> strategyCategoryMapper.insert(sc));

        return Result.success("创建攻略成功", strategy.getId());
    }

    // 获取攻略详情（关联作者+分类信息）
    @Override
    public Result getStrategyDetail(Long strategyId) {
        // 1. 校验攻略ID
        if (strategyId == null) {
            return Result.paramError("攻略ID不能为空");
        }

        // 2. 查询攻略主信息（仅正常状态）
        TravelStrategy strategy = travelStrategyMapper.selectOne(
                new LambdaQueryWrapper<TravelStrategy>()
                        .eq(TravelStrategy::getId, strategyId)
                        .eq(TravelStrategy::getStatus, 1)
        );
        if (strategy == null) {
            return Result.notFound("攻略不存在或已删除");
        }

        // 3. 累加浏览量（Redis+数据库双写：先更Redis，再异步更数据库，提升性能）
        redisUtils.incrementStrategyViewCount(strategyId);
        strategy.setViewCount(strategy.getViewCount() + 1);
        travelStrategyMapper.updateById(strategy);

        // 4. 查询作者信息（隐藏密码）
        User author = userMapper.selectById(strategy.getUserId());
        if (author != null) {
            author.setPassword(null);
        }

        // 5. 查询关联的分类信息
        List<StrategyCategory> scList = strategyCategoryMapper.selectList(
                new LambdaQueryWrapper<StrategyCategory>()
                        .eq(StrategyCategory::getStrategyId, strategyId)
        );
        List<Integer> categoryIds = scList.stream()
                .map(StrategyCategory::getCategoryId)
                .collect(Collectors.toList());
        List<Category> categories = categoryMapper.selectBatchIds(categoryIds);

        // 6. 封装结果（用HashMap避免创建额外VO）
//        return Result.success("获取攻略详情成功", new java.util.HashMap<String, Object>() {{
//            put("strategy", strategy);
//            put("author", author);
//            put("categories", categories);
//        }});
        Map<String, Object> resultMap = new HashMap<>(3);
        resultMap.put("strategy", strategy);
        resultMap.put("author", author);
        resultMap.put("categories", categories);

        return Result.success("获取攻略详情成功", resultMap);
    }

    // 更新攻略（事务保证：先删旧关联，再插新关联）
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result updateStrategy(StrategyReqDTO strategyReq, Long userId, MultipartFile coverFile) {
        // 1. 校验攻略ID和用户权限（仅作者可更新）
        Long strategyId = strategyReq.getId();
        if (strategyId == null) {
            return Result.paramError("攻略ID不能为空");
        }

        TravelStrategy oldStrategy = travelStrategyMapper.selectById(strategyId);
        if (oldStrategy == null) {
            return Result.notFound("攻略不存在");
        }
        if (!oldStrategy.getUserId().equals(userId)) {
            return Result.forbidden("无权限更新此攻略");
        }

        // 处理封面图：若传新图则上传，否则保留原图
        String coverImageUrl = oldStrategy.getCoverImage();  // 默认保留原URL
        if (coverFile != null && !coverFile.isEmpty()) {
                coverImageUrl = fileUploadUtils.uploadFile(coverFile, COVER_IMAGE_DIR);  // 上传新图覆盖原URL
        }


        // 2. 构建更新后的攻略实体
        TravelStrategy newStrategy = new TravelStrategy();
        BeanUtils.copyProperties(strategyReq, newStrategy);
        newStrategy.setId(strategyId);
        newStrategy.setCoverImage(coverImageUrl);  // 赋值封面图URL（新图/原图）
        // 保留原统计数（浏览量、点赞数等不允许手动更新）
        newStrategy.setViewCount(oldStrategy.getViewCount());
        newStrategy.setLikeCount(oldStrategy.getLikeCount());
        newStrategy.setCollectCount(oldStrategy.getCollectCount());
        newStrategy.setCommentCount(oldStrategy.getCommentCount());

        // 3. 更新攻略主表
        int updateResult = travelStrategyMapper.updateById(newStrategy);
        if (updateResult <= 0) {
            return Result.error("更新攻略失败");
        }

        // 4. 删除旧的分类关联
        strategyCategoryMapper.delete(
                new LambdaQueryWrapper<StrategyCategory>()
                        .eq(StrategyCategory::getStrategyId, strategyId)
        );

        // 5. 插入新的分类关联
        List<Integer> categoryIds = strategyReq.getCategoryIds();
        List<StrategyCategory> strategyCategories = categoryIds.stream().map(categoryId -> {
            StrategyCategory sc = new StrategyCategory();
            sc.setStrategyId(strategyId);
            sc.setCategoryId(categoryId);
            return sc;
        }).collect(Collectors.toList());
        strategyCategories.forEach(sc -> strategyCategoryMapper.insert(sc));

        return Result.success("更新攻略成功");
    }

    // 软删除攻略（更新status为2）
    @Override
    public Result deleteStrategy(Long strategyId, Long userId) {
        // 1. 校验权限
        TravelStrategy strategy = travelStrategyMapper.selectById(strategyId);
        if (strategy == null) {
            return Result.notFound("攻略不存在");
        }
        if (!strategy.getUserId().equals(userId)) {
            return Result.forbidden("无权限删除此攻略");
        }

        // 2. 软删除（不物理删除，保留数据）
        TravelStrategy updateStrategy = new TravelStrategy();
        updateStrategy.setId(strategyId);
        updateStrategy.setStatus(2); // 状态2表示删除

        int deleteResult = travelStrategyMapper.updateById(updateStrategy);
        if (deleteResult <= 0) {
            return Result.error("删除攻略失败");
        }

        return Result.success("删除攻略成功");
    }


    // 分页查询攻略
    @Override
    public Result getStrategyPage(StrategyPageQueryDTO strategyDTO) {
        // 如果是热榜排序，直接调用现有的 getHotStrategies 方法
        if ("hotDesc".equals(strategyDTO.getSort())) {
            // 热榜模式下忽略分类和关键词筛选，直接返回热门攻略
            return getHotStrategies(50); // 最多50条
        }

        // 1. 构建分页对象（默认第1页，每页10条）
        Page<TravelStrategy> page = PageUtils.createPage(strategyDTO.getPageNum(), strategyDTO.getPageSize());

        // 2. 构建查询条件（仅正常状态的攻略）
        LambdaQueryWrapper<TravelStrategy> wrapper = new LambdaQueryWrapper<TravelStrategy>()
                .eq(TravelStrategy::getStatus, 1);

        // 分类筛选（若传了分类ID，关联中间表查询）
        if (strategyDTO.getCategoryId() != null && strategyDTO.getCategoryId() > 0) {
            // 先查该分类下的所有攻略ID
            List<StrategyCategory> scList = strategyCategoryMapper.selectList(
                    new LambdaQueryWrapper<StrategyCategory>().eq(StrategyCategory::getCategoryId, strategyDTO.getCategoryId())
            );
            List<Long> strategyIds = scList.stream()
                    .map(StrategyCategory::getStrategyId)
                    .collect(Collectors.toList());
            if (strategyIds.isEmpty()) {
                // 无匹配攻略，返回空列表
                return Result.success("查询成功", PageUtils.wrapPageResult(page.setRecords(new ArrayList<>())));
            }
            wrapper.in(TravelStrategy::getId, strategyIds);
        }

        // 关键词搜索（标题+摘要+目的地+用户名）
        if (StringUtils.hasText(strategyDTO.getKeyword())) {

            // 先根据关键词查询匹配的用户ID
            LambdaQueryWrapper<User> userWrapper = new LambdaQueryWrapper<User>()
                    .like(User::getUsername, strategyDTO.getKeyword())
                    .select(User::getId);
            List<User> matchedUsers = userMapper.selectList(userWrapper);
            List<Long> matchedUserIds = matchedUsers.stream()
                    .map(User::getId)
                    .collect(Collectors.toList());

            wrapper.and(w -> w.like(TravelStrategy::getTitle, strategyDTO.getKeyword())
                    .or().like(TravelStrategy::getSummary, strategyDTO.getKeyword())
                    .or().like(TravelStrategy::getDestination, strategyDTO.getKeyword()))
                    .or().in(!matchedUserIds.isEmpty(), TravelStrategy::getUserId, matchedUserIds);
        }

        // 排序逻辑（按DTO传入的sort字段，默认按创建时间降序）
        switch (strategyDTO.getSort()) {
            case "viewDesc":
                wrapper.orderByDesc(TravelStrategy::getViewCount);
                break;
            case "likeDesc":
                wrapper.orderByDesc(TravelStrategy::getLikeCount);
                break;
            default: // 包含默认值"createTimeDesc"及其他非法值，统一按创建时间降序
                wrapper.orderByDesc(TravelStrategy::getCreateTime);
        }

        // 3. 执行分页查询
        IPage<TravelStrategy> strategyPage = travelStrategyMapper.selectPage(page, wrapper);

        // 4. 设置作者信息
        List<TravelStrategy> records = strategyPage.getRecords();
        if (records != null && !records.isEmpty()) {
            // 提取所有用户ID
            List<Long> userIds = records.stream()
                    .map(TravelStrategy::getUserId)
                    .distinct()
                    .collect(Collectors.toList());

            // 批量查询用户信息
            if (!userIds.isEmpty()) {
                List<User> users = userMapper.selectBatchIds(userIds);
                Map<Long, User> userMap = users.stream()
                        .collect(Collectors.toMap(User::getId, user -> user));

                // 设置作者信息到攻略对象
                for (TravelStrategy strategy : records) {
                    User author = userMap.get(strategy.getUserId());
                    if (author != null) {
                        strategy.setAuthorUsername(author.getUsername());
                        strategy.setAuthorAvatar(author.getAvatar());
                    }
                }
            }
        }

        // 5. 封装分页结果
        return Result.success("查询攻略列表成功", PageUtils.wrapPageResult(strategyPage));
    }

    // 查询用户发布的攻略
    @Override
    public Result getUserStrategies(Long userId, PageDTO pageDTO) {
        if (userId == null) {
            return Result.paramError("用户ID不能为空");
        }

        Page<TravelStrategy> page = PageUtils.createPage(pageDTO.getPageNum(), pageDTO.getPageSize());
        IPage<TravelStrategy> strategyPage = travelStrategyMapper.selectPage(
                page,
                new LambdaQueryWrapper<TravelStrategy>()
                        .eq(TravelStrategy::getUserId, userId)
                        .eq(TravelStrategy::getStatus, 1)
                        .orderByDesc(TravelStrategy::getCreateTime)
        );

        return Result.success("查询用户攻略成功", PageUtils.wrapPageResult(strategyPage));
    }

    // 获取热门攻略（优化版：多维度加权+时间衰减+Redis缓存）
    @Override
    public Result getHotStrategies(Integer limit) {
        // 1. 处理参数默认值和合法性
        // 默认取前10条，最多取50条（避免返回数据过多影响性能）
        if (limit == null || limit <= 0) {
            limit = 10;
        }
        if (limit > 50) {
            limit = 50;
        }

        // 2. 先查询Redis缓存（缓存命中则直接返回，减少数据库压力）
        String cacheKey = HOT_STRATEGY_CACHE_KEY + limit;
        List<TravelStrategy> hotStrategies = getHotStrategiesFromCache(cacheKey);
        if (hotStrategies != null && !hotStrategies.isEmpty()) {
            return Result.success("获取热门攻略成功（缓存）", hotStrategies);
        }

        // 3. 缓存未命中，查询数据库（调用自定义XML接口）
        hotStrategies = travelStrategyMapper.selectHotStrategies(limit);

        // 4. 将查询结果存入Redis缓存（设置10分钟过期）
        setHotStrategiesToCache(cacheKey, hotStrategies);

        return Result.success("获取热门攻略成功（数据库）", hotStrategies);
    }

    // 从Redis缓存获取热门攻略
    private List<TravelStrategy> getHotStrategiesFromCache(String cacheKey) {
        try {
            String cacheValue = redisUtils.getString(cacheKey);
            if (StringUtils.hasText(cacheValue)) {
                // 反序列化JSON为TravelStrategy列表
                return JSON.parseArray(cacheValue, TravelStrategy.class);
            }
        } catch (Exception e) {
            // 缓存读取异常时，不影响主流程，直接返回null（走数据库查询）
            e.printStackTrace();
        }
        return null;
    }

    // 将热门攻略存入Redis缓存
    private void setHotStrategiesToCache(String cacheKey, List<TravelStrategy> hotStrategies) {
        try {
            if (hotStrategies != null && !hotStrategies.isEmpty()) {
                // 序列化列表为JSON字符串
                String cacheValue = JSON.toJSONString(hotStrategies);
                // 存入Redis，设置过期时间
                redisUtils.setString(cacheKey, cacheValue, HOT_STRATEGY_CACHE_EXPIRE, TimeUnit.MINUTES);
            }
        } catch (Exception e) {
            // 缓存存储异常时，不影响主流程（仅下次查询走数据库）
            e.printStackTrace();
        }
    }


    // 获取关注的人的攻略列表（分页）
    @Override
    public Result getFollowedStrategies(PageDTO pageDTO, Long userId) {

        // 1. 构建分页对象
        Page<TravelStrategy> page = PageUtils.createPage(pageDTO.getPageNum(), pageDTO.getPageSize());

        // 2. 查询用户关注的人列表
        LambdaQueryWrapper<Follow> followWrapper = new LambdaQueryWrapper<>();
        followWrapper.eq(Follow::getFromUserId, userId);
        List<Follow> followList = followMapper.selectList(followWrapper);

        if (followList.isEmpty()) {
            // 没有关注任何人，返回空列表
            return Result.success("查询成功", PageUtils.wrapPageResult(page.setRecords(new ArrayList<>())));
        }

        // 3. 提取关注的用户ID
        List<Long> followedUserIds = followList.stream()
                .map(Follow::getToUserId)
                .collect(Collectors.toList());

        // 4. 构建查询条件：查询关注用户发布的正常状态攻略，按创建时间降序
        LambdaQueryWrapper<TravelStrategy> wrapper = new LambdaQueryWrapper<TravelStrategy>()
                .in(TravelStrategy::getUserId, followedUserIds)
                .eq(TravelStrategy::getStatus, 1)
                .orderByDesc(TravelStrategy::getCreateTime);

        // 5. 执行分页查询
        IPage<TravelStrategy> strategyPage = travelStrategyMapper.selectPage(page, wrapper);

        // 6. 设置作者信息
        List<TravelStrategy> records = strategyPage.getRecords();
        if (records != null && !records.isEmpty()) {
            // 提取所有用户ID
            List<Long> userIds = records.stream()
                    .map(TravelStrategy::getUserId)
                    .distinct()
                    .collect(Collectors.toList());

            // 批量查询用户信息
            if (!userIds.isEmpty()) {
                List<User> users = userMapper.selectBatchIds(userIds);
                Map<Long, User> userMap = users.stream()
                        .collect(Collectors.toMap(User::getId, user -> user));

                // 设置作者信息到攻略对象
                for (TravelStrategy strategy : records) {
                    User author = userMap.get(strategy.getUserId());
                    if (author != null) {
                        strategy.setAuthorUsername(author.getUsername());
                        strategy.setAuthorAvatar(author.getAvatar());
                    }
                }
            }
        }

        // 7. 封装分页结果
        return Result.success("查询关注的人的攻略成功", PageUtils.wrapPageResult(strategyPage));
    }

}