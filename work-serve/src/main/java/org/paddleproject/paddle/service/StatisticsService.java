package org.paddleproject.paddle.service;

import org.paddleproject.paddle.entity.Statistics;
import java.util.List;
import java.util.Map;

public interface StatisticsService {
    
    // 获取所有统计数据
    List<Statistics> getAllStatistics();
    
    // 获取首页统计数据
    Map<String, Long> getHomePageStatistics();
    
    // 增加访问量
    void incrementPageViews();
    
    // 增加学习样本量
    void incrementLearningSamples();
    
    // 增加职业推荐数量
    void incrementCareerRecommendations();
    
    // 初始化统计数据
    void initializeStatistics();
    
    // 根据类型获取统计数据
    Statistics getStatisticsByType(String statType);
    
    // 更新统计数据
    boolean updateStatistics(Statistics statistics);
    
    // 获取训练数据数量
    Long getTrainingDataCount();
} 