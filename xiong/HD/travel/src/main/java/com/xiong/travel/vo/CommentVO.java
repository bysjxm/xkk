package com.xiong.travel.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 评论展示VO（前端所需完整信息）
 */
@Data
public class CommentVO {

    /**
     * 评论ID
     */
    private Long id;

    /**
     * 攻略ID
     */
    private Long strategyId;

    /**
     * 评论用户信息（仅返回头像、用户名，隐藏敏感字段）
     */
    private UserSimpleVO user;

    /**
     * 父评论信息（仅回复时返回，包含父评论ID、父评论用户、父评论内容）
     */
    private ParentCommentVO parentComment;

    /**
     * 评论内容
     */
    private String content;

    /**
     * 评论点赞数
     */
    private Integer likeCount;

    /**
     * 当前用户是否点赞该评论（true=已点赞，false=未点赞）
     */
    private Boolean isLiked;

    /**
     * 评论时间
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    // 内部类：简化的用户信息（隐藏密码等敏感字段）
    @Data
    public static class UserSimpleVO {

        private Long id;
        private String username;
        private String avatar;
    }

    // 内部类：父评论简化信息（仅返回前端所需字段）
    @Data
    public static class ParentCommentVO {

        private Long id;
        private UserSimpleVO user;
        private String content;
    }
}