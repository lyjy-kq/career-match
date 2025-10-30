package org.paddleproject.paddle.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.paddleproject.paddle.entity.Statistics;

import java.util.List;

@Mapper
public interface StatisticsMapper {
    
    // 根据统计类型获取统计数据
    Statistics getStatisticsByType(@Param("statType") String statType);
    
    // 获取所有统计数据
    List<Statistics> getAllStatistics();
    
    // 插入新的统计数据
    int insertStatistics(Statistics statistics);
    
    // 更新统计数据
    int updateStatistics(Statistics statistics);
    
    // 增加统计数值
    int incrementStatValue(@Param("statType") String statType, @Param("increment") Long increment);
    
    // 根据统计类型删除数据
    int deleteStatisticsByType(@Param("statType") String statType);
    
    // 获取训练数据数量（从id_describe2表和job_skill_2022表统计）
    Long getTrainingDataCount();
} 