package com.xiong.travel.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xiong.travel.common.PageUtils;
import com.xiong.travel.common.Result;
import com.xiong.travel.dto.request.CommentLikeReqDTO;
import com.xiong.travel.dto.CommentPageQueryDTO;
import com.xiong.travel.dto.request.CommentPublishReqDTO;
import com.xiong.travel.vo.CommentVO;
import com.xiong.travel.entity.Comment;
import com.xiong.travel.entity.TravelStrategy;
import com.xiong.travel.entity.User;
import com.xiong.travel.mapper.CommentMapper;
import com.xiong.travel.mapper.TravelStrategyMapper;
import com.xiong.travel.mapper.UserMapper;
import com.xiong.travel.service.CommentService;
import com.xiong.travel.util.RedisUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class CommentServiceImpl implements CommentService {

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private TravelStrategyMapper travelStrategyMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private RedisUtils redisUtils;

    // Redis键前缀：评论点赞状态（key=comment:like:{commentId}:{userId}，value=1表示已点赞）
    private static final String COMMENT_LIKE_KEY_PREFIX = "comment:like:";

    // 发表/回复评论：事务保证“新增评论”与“更新攻略评论数”原子性
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result publishComment(CommentPublishReqDTO commentReq, Long userId) {
        Long strategyId = commentReq.getStrategyId();
        Long parentId = commentReq.getParentId();
        String content = commentReq.getContent();

        // 1. 校验攻略是否存在且状态正常（status=1）
        TravelStrategy strategy = travelStrategyMapper.selectById(strategyId);
        if (strategy == null || strategy.getStatus() != 1) {
            return Result.notFound("攻略不存在或已删除，无法评论");
        }

        // 2. 若为回复评论（parentId≠0），校验父评论是否存在且状态正常
        if (parentId != 0) {
            Comment parentComment = commentMapper.selectById(parentId);
            if (parentComment == null || parentComment.getStatus() != 1) {
                return Result.notFound("父评论不存在或已删除，无法回复");
            }
            // 额外校验：父评论必须属于当前攻略（避免跨攻略回复）
            if (!parentComment.getStrategyId().equals(strategyId)) {
                return Result.paramError("父评论与当前攻略不匹配，无法回复");
            }
        }

        // 3. 校验用户是否存在（避免无效用户评论）
        User user = userMapper.selectById(userId);
        if (user == null || user.getStatus() != 1) {
            return Result.error("用户不存在或已被封禁，无法评论");
        }

        // 4. 新增评论记录
        Comment newComment = new Comment();
        newComment.setStrategyId(strategyId);
        newComment.setUserId(userId);
        newComment.setParentId(parentId);
        newComment.setContent(content);
        newComment.setLikeCount(0); // 默认点赞数0
        newComment.setStatus(1); // 默认状态正常
        int insertResult = commentMapper.insert(newComment);
        if (insertResult <= 0) {
            return Result.error("评论发表失败，请稍后再试");
        }

        // 5. 更新攻略表的评论数（原评论数+1）
        int newCommentCount = strategy.getCommentCount() + 1;
        TravelStrategy updateStrategy = new TravelStrategy();
        updateStrategy.setId(strategyId);
        updateStrategy.setCommentCount(newCommentCount);
        travelStrategyMapper.updateById(updateStrategy);

        // 6. 返回结果（含新增评论ID）
        Map<String, Object> data = new HashMap<>();
        data.put("commentId", newComment.getId());
        return Result.success(parentId == 0 ? "评论发表成功" : "回复发表成功", data);
    }

    // 删除评论：软删除（更新status=2），仅作者可删除
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result deleteComment(Long commentId, Long userId) {
        // 1. 校验评论ID非空
        if (commentId == null) {
            return Result.paramError("评论ID不能为空");
        }

        // 2. 校验评论是否存在且状态正常
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null || comment.getStatus() != 1) {
            return Result.notFound("评论不存在或已删除");
        }

        // 3. 权限校验：仅评论作者可删除
        if (!comment.getUserId().equals(userId)) {
            return Result.forbidden("无权限删除此评论（仅作者可删除）");
        }

        // 4. 软删除评论（更新status=2，保留数据）
        Comment updateComment = new Comment();
        updateComment.setId(commentId);
        updateComment.setStatus(2);
        int deleteResult = commentMapper.updateById(updateComment);
        if (deleteResult <= 0) {
            return Result.error("评论删除失败，请稍后再试");
        }

        // 5. 更新攻略表的评论数（原评论数-1，确保不小于0）
        TravelStrategy strategy = travelStrategyMapper.selectById(comment.getStrategyId());
        if (strategy != null) {
            int newCommentCount = Math.max(strategy.getCommentCount() - 1, 0);
            TravelStrategy updateStrategy = new TravelStrategy();
            updateStrategy.setId(strategy.getId());
            updateStrategy.setCommentCount(newCommentCount);
            travelStrategyMapper.updateById(updateStrategy);
        }

        // 6. 清除该评论的Redis点赞缓存（避免无效点赞状态）
        clearCommentLikeCache(commentId);

        return Result.success("评论删除成功");
    }

    // 评论点赞：防重复点赞（Redis缓存+数据库唯一约束兜底）
    @Override
    public Result likeComment(CommentLikeReqDTO likeReq, Long userId) {
        Long commentId = likeReq.getCommentId();

        // 1. 校验评论是否存在且状态正常
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null || comment.getStatus() != 1) {
            return Result.notFound("评论不存在或已删除，无法点赞");
        }

        // 2. 防重复点赞（先查Redis缓存，命中则直接返回）
        String likeCacheKey = getCommentLikeCacheKey(commentId, userId);
        if (Boolean.TRUE.equals(redisUtils.isInBlacklist(likeCacheKey))) { // 复用RedisUtils的黑名单方法判断缓存是否存在
            return Result.error("已点赞该评论，无需重复操作");
        }

        // 3. 更新评论点赞数（原点赞数+1）
        int newLikeCount = comment.getLikeCount() + 1;
        Comment updateComment = new Comment();
        updateComment.setId(commentId);
        updateComment.setLikeCount(newLikeCount);
        int updateResult = commentMapper.updateById(updateComment);
        if (updateResult <= 0) {
            return Result.error("评论点赞失败，请稍后再试");
        }

        // 4. 将点赞状态存入Redis（过期时间7天，平衡实时性与缓存占用）
        redisUtils.addBlacklist(likeCacheKey, 60 * 60 * 24 * 7);

        // 5. 返回结果（含更新后的点赞数）
        Map<String, Object> data = new HashMap<>();
        data.put("likeCount", newLikeCount);
        return Result.success("评论点赞成功", data);
    }

    // 取消点赞评论：清除Redis缓存+更新点赞数
    @Override
    public Result cancelLikeComment(CommentLikeReqDTO likeReq, Long userId) {
        Long commentId = likeReq.getCommentId();

        // 1. 校验评论是否存在且状态正常
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null || comment.getStatus() != 1) {
            return Result.notFound("评论不存在或已删除，无法取消点赞");
        }

        // 2. 校验是否已点赞（查Redis缓存，未命中则返回）
        String likeCacheKey = getCommentLikeCacheKey(commentId, userId);
        if (!Boolean.TRUE.equals(redisUtils.isInBlacklist(likeCacheKey))) {
            return Result.error("未点赞该评论，无法取消");
        }

        // 3. 更新评论点赞数（原点赞数-1，确保不小于0）
        int newLikeCount = Math.max(comment.getLikeCount() - 1, 0);
        Comment updateComment = new Comment();
        updateComment.setId(commentId);
        updateComment.setLikeCount(newLikeCount);
        int updateResult = commentMapper.updateById(updateComment);
        if (updateResult <= 0) {
            return Result.error("取消评论点赞失败，请稍后再试");
        }

        // 4. 清除Redis中的点赞缓存
        redisUtils.removeFromBlacklist(likeCacheKey);

        // 5. 返回结果（含更新后的点赞数）
        Map<String, Object> data = new HashMap<>();
        data.put("likeCount", newLikeCount);
        return Result.success("取消评论点赞成功", data);
    }

    // 分页查询攻略评论列表：关联用户信息、父评论信息，返回VO给前端
    @Override
    public Result getStrategyComments(CommentPageQueryDTO queryDTO, Long userId) {
        Long strategyId = queryDTO.getStrategyId();
        Integer pageNum = queryDTO.getPageNum();
        Integer pageSize = queryDTO.getPageSize();

        // 1. 校验攻略是否存在且状态正常
        TravelStrategy strategy = travelStrategyMapper.selectById(strategyId);
        if (strategy == null || strategy.getStatus() != 1) {
            return Result.notFound("攻略不存在或已删除，无法查询评论");
        }

        // 2. 构建分页对象+查询条件（仅查询正常状态的评论，按时间降序）
        Page<Comment> commentPage = PageUtils.createPage(pageNum, pageSize);
        LambdaQueryWrapper<Comment> commentWrapper = new LambdaQueryWrapper<>();
        commentWrapper.eq(Comment::getStrategyId, strategyId)
                .eq(Comment::getStatus, 1)
                .orderByDesc(Comment::getCreateTime); // 最新评论在前

        // 3. 执行分页查询
        IPage<Comment> commentPageResult = commentMapper.selectPage(commentPage, commentWrapper);
        List<Comment> commentList = commentPageResult.getRecords();
        if (commentList.isEmpty()) {
            // 无评论记录，返回空列表
            return Result.success("查询成功", PageUtils.wrapPageResult(commentPageResult.setRecords(null)));
        }

        // 4. 批量查询所需关联数据（用户信息、父评论信息），避免N+1查询
        // 4.1 提取所有用户ID（评论作者+父评论作者）
        Set<Long> userIds = new HashSet<>();
        // 提取评论作者ID
        commentList.forEach(comment -> userIds.add(comment.getUserId()));
        // 提取父评论作者ID（仅parentId≠0的评论）
        List<Long> parentCommentIds = commentList.stream()
                .filter(comment -> comment.getParentId() != 0)
                .map(Comment::getParentId)
                .collect(Collectors.toList());
        if (!parentCommentIds.isEmpty()) {
            List<Comment> parentComments = commentMapper.selectBatchIds(parentCommentIds);
            parentComments.forEach(parentComment -> userIds.add(parentComment.getUserId()));
        }

        // 4.2 批量查询用户信息（仅返回头像、用户名，隐藏敏感字段）
        Map<Long, CommentVO.UserSimpleVO> userMap = new HashMap<>();
        if (!userIds.isEmpty()) {
            List<User> users = userMapper.selectBatchIds(userIds);
            users.forEach(user -> {
                CommentVO.UserSimpleVO userVO = new CommentVO.UserSimpleVO();
                userVO.setId(user.getId());
                userVO.setUsername(user.getUsername());
                userVO.setAvatar(user.getAvatar());
                userMap.put(user.getId(), userVO);
            });
        }

        // 4.3 批量查询父评论信息（仅parentId≠0的评论需要）
        Map<Long, Comment> parentCommentMap = new HashMap<>();
        if (!parentCommentIds.isEmpty()) {
            List<Comment> parentComments = commentMapper.selectBatchIds(parentCommentIds);
            parentComments.forEach(parentComment -> parentCommentMap.put(parentComment.getId(), parentComment));
        }

        // 5. 转换Comment为CommentVO（前端所需格式）
        List<CommentVO> commentVOList = commentList.stream().map(comment -> {
            CommentVO commentVO = new CommentVO();
            BeanUtils.copyProperties(comment, commentVO);

            // 5.1 设置评论作者信息
            CommentVO.UserSimpleVO userVO = userMap.get(comment.getUserId());
            commentVO.setUser(userVO);

            // 5.2 设置父评论信息（仅parentId≠0时）
            if (comment.getParentId() != 0) {
                Comment parentComment = parentCommentMap.get(comment.getParentId());
                if (parentComment != null) {
                    CommentVO.ParentCommentVO parentVO = new CommentVO.ParentCommentVO();
                    parentVO.setId(parentComment.getId());
                    parentVO.setContent(parentComment.getContent());
                    parentVO.setUser(userMap.get(parentComment.getUserId()));
                    commentVO.setParentComment(parentVO);
                }
            }

            // 5.3 设置当前用户是否点赞该评论（从Redis获取状态）
            String likeCacheKey = getCommentLikeCacheKey(comment.getId(), userId);
            commentVO.setIsLiked(Boolean.TRUE.equals(redisUtils.isInBlacklist(likeCacheKey)));

            return commentVO;
        }).collect(Collectors.toList());

        // 6. 封装分页结果（替换Comment为CommentVO）
        IPage<CommentVO> commentVOPage = new Page<>();
        commentVOPage.setTotal(commentPageResult.getTotal());
        commentVOPage.setPages(commentPageResult.getPages());
        commentVOPage.setCurrent(commentPageResult.getCurrent());
        commentVOPage.setSize(commentPageResult.getSize());
        commentVOPage.setRecords(commentVOList);

        //return Result.success("查询攻略评论成功", PageUtils.wrapPageResult(commentVOPage));
        Result result = PageUtils.wrapPageResult(commentVOPage);
        return result;
    }

    // 生成评论点赞的Redis缓存Key
    private String getCommentLikeCacheKey(Long commentId, Long userId) {
        return COMMENT_LIKE_KEY_PREFIX + commentId + ":" + userId;
    }

    // 清除某条评论的所有Redis点赞缓存（用于评论删除时）
    private void clearCommentLikeCache(Long commentId) {
        try {
            // 此处简化处理：实际项目可通过Redis的Key过期策略自动清理
            String pattern = COMMENT_LIKE_KEY_PREFIX + commentId + ":*";
            redisUtils.removeFromBlacklist(pattern);
        } catch (Exception e) {
            // 缓存清理失败不影响主流程，仅打印日志
            e.printStackTrace();
        }
    }


}