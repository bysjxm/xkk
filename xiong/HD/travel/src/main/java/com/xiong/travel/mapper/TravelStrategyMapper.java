package com.xiong.travel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xiong.travel.entity.TravelStrategy;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface TravelStrategyMapper extends BaseMapper<TravelStrategy> {

    // 自定义查询热门攻略（多维度加权+时间衰减）
    List<TravelStrategy> selectHotStrategies(@Param("limit") Integer limit);

    // 统计用户所有攻略的总点赞数
    Integer sumUserStrategyLikeCount(@Param("userId") Long userId);

}
