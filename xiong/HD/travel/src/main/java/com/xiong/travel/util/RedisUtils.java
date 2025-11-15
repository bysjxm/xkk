package com.xiong.travel.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * Redis工具类：用于JWT黑名单管理、通用缓存操作
 */
@Component
public class RedisUtils {

    // Redis键前缀
    private static final String JWT_BLACKLIST_PREFIX = "jwt:blacklist:";
    private static final String STRATEGY_VIEW_PREFIX = "strategy:view:"; // 攻略浏览量
    private static final String HOT_STRATEGY_PREFIX = "hot:strategy:"; // 热门攻略

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 将Token加入黑名单
     */
    public void addBlacklist(String token, long expireSeconds) {
        if (expireSeconds <= 0) {
            return;
        }
        String key = JWT_BLACKLIST_PREFIX + token;
        stringRedisTemplate.opsForValue().set(key, "", expireSeconds, TimeUnit.SECONDS);
    }

    /**
     * 检查Token是否在黑名单中
     */
    public boolean isInBlacklist(String token) {
        String key = JWT_BLACKLIST_PREFIX + token;
        return Boolean.TRUE.equals(stringRedisTemplate.hasKey(key));
    }

    /**
     * 从黑名单移除Token
     */
    public void removeFromBlacklist(String token) {
        String key = JWT_BLACKLIST_PREFIX + token;
        stringRedisTemplate.delete(key);
    }


    /**
     * 存储字符串到Redis
     * @param key 键
     * @param value 值
     * @param timeout 过期时间
     * @param unit 时间单位
     */
    public void setString(String key, String value, long timeout, TimeUnit unit) {
        stringRedisTemplate.opsForValue().set(key, value, timeout, unit);
    }

    /**
     * 从Redis获取字符串
     * @param key 键
     * @return 值（null表示无数据或过期）
     */
    public String getString(String key) {
        return stringRedisTemplate.opsForValue().get(key);
    }

    /**
     * 增加攻略浏览量
     */
    public Long incrementStrategyViewCount(Long strategyId) {
        String key = STRATEGY_VIEW_PREFIX + strategyId;
        return stringRedisTemplate.opsForValue().increment(key);
    }

    /**
     * 获取攻略浏览量
     */
    public Long getStrategyViewCount(Long strategyId) {
        String key = STRATEGY_VIEW_PREFIX + strategyId;
        String count = stringRedisTemplate.opsForValue().get(key);
        return count != null ? Long.parseLong(count) : 0;
    }
}