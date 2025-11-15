package com.xiong.travel.vo;

import com.xiong.travel.entity.TravelStrategy;
import lombok.Data;

import java.util.List;

/**
 * 个人主页展示VO（聚合所有需展示的数据）
 */
@Data
public class UserHomeVO {
    // 上半部分：用户基础信息
    private Long userId;                // 用户ID（用于前端跳转）
    private String username;            // 用户名
    private String avatar;              // 头像URL
    private String backgroundImage;     // 主页背景图URL
    private String introduction;        // 个人简介
    private Integer followCount;        // 关注数（用户关注的人数）
    private Integer fanCount;           // 粉丝数（关注用户的人数）
    private Integer totalLikeCount;     // 攻略总点赞数（该用户所有攻略的like_count之和）
    private Boolean isFollowed;         // 当前登录用户是否关注目标用户（true=已关注，false=未关注）
    private String followStatus;        // 关注状态 follow-关注 followed-已关注 mutual-互相关注
    private Long ownStrategyCount;      // 自己发布的作品数
    private Long likeStrategyCount;     // 自己对攻略的点赞数
    private Long collectStrategyCount;  // 自己对攻略的收藏数

    // 下半部分：分类数据（分页，复用现有分页结果格式）
    private PageResult<TravelStrategy> ownStrategies;    // 自己的攻略作品
    private PageResult<TravelStrategy> likedStrategies;   // 点赞的攻略作品
    private PageResult<TravelStrategy> collectedStrategies; // 收藏的攻略作品

    // 分页结果内部类（复用PageUtils.PageResult的结构）
    @Data
    public static class PageResult<T> {

        private long total;        // 总记录数
        private long pages;        // 总页数
        private long current;      // 当前页码
        private long size;         // 每页条数
        private List<T> records;   // 数据列表
    }
}