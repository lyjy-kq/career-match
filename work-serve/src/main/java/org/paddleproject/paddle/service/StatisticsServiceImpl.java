package org.paddleproject.paddle.service;

import lombok.extern.slf4j.Slf4j;
import org.paddleproject.paddle.entity.Statistics;
import org.paddleproject.paddle.mapper.StatisticsMapper;
import org.paddleproject.paddle.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class StatisticsServiceImpl implements StatisticsService {

    @Autowired
    private StatisticsMapper statisticsMapper;
    
    @Autowired
    private UserMapper userMapper;

    @Override
    public List<Statistics> getAllStatistics() {
        return statisticsMapper.getAllStatistics();
    }

    @Override
    public Map<String, Long> getHomePageStatistics() {
        Map<String, Long> stats = new HashMap<>();
        
        // 获取访问量 - 从数据库读取真实数据
        Statistics pageViews = statisticsMapper.getStatisticsByType("page_views");
        stats.put("pageViews", pageViews != null ? pageViews.getStatValue() : 0L);
        
        // 获取注册用户量 - 从用户表读取真实用户数量
        Long userCount = userMapper.getUserCount();
        stats.put("registeredUsers", userCount != null ? userCount : 0L);
        
        // 获取学习样本量 - 从训练数据表读取真实数据数量
        Long trainingDataCount = getTrainingDataCount();
        stats.put("learningSamples", trainingDataCount != null ? trainingDataCount : 0L);
        
        // 获取职业推荐数量 - 从数据库读取真实数据
        Statistics careerRecommendations = statisticsMapper.getStatisticsByType("career_recommendations");
        stats.put("careerRecommendations", careerRecommendations != null ? careerRecommendations.getStatValue() : 0L);
        
        return stats;
    }

    @Override
    public void incrementPageViews() {
        try {
            int result = statisticsMapper.incrementStatValue("page_views", 1L);
            if (result == 0) {
                // 如果记录不存在，创建新记录，初始值为1
                Statistics stats = new Statistics("page_views", 1L, "网站访问量统计");
                statisticsMapper.insertStatistics(stats);
            }
            log.info("访问量增加成功");
        } catch (Exception e) {
            log.error("增加访问量失败", e);
        }
    }

    @Override
    public void incrementLearningSamples() {
        try {
            int result = statisticsMapper.incrementStatValue("learning_samples", 1L);
            if (result == 0) {
                // 如果记录不存在，创建新记录，初始值为1
                Statistics stats = new Statistics("learning_samples", 1L, "学习样本量统计");
                statisticsMapper.insertStatistics(stats);
            }
            log.info("学习样本量增加成功");
        } catch (Exception e) {
            log.error("增加学习样本量失败", e);
        }
    }

    @Override
    public void incrementCareerRecommendations() {
        try {
            int result = statisticsMapper.incrementStatValue("career_recommendations", 1L);
            if (result == 0) {
                // 如果记录不存在，创建新记录，初始值为1
                Statistics stats = new Statistics("career_recommendations", 1L, "已生成职业推荐统计");
                statisticsMapper.insertStatistics(stats);
            }
            log.info("职业推荐数量增加成功");
        } catch (Exception e) {
            log.error("增加职业推荐数量失败", e);
        }
    }

    @Override
    public void initializeStatistics() {
        try {
            // 只初始化不存在的统计记录，不设置初始值
            // 注意：不再初始化registered_users，因为会从用户表读取
            String[] statTypes = {"page_views", "learning_samples", "career_recommendations"};
            String[] descriptions = {"网站访问量统计", "学习样本量统计", "已生成职业推荐统计"};
            
            for (int i = 0; i < statTypes.length; i++) {
                Statistics existing = statisticsMapper.getStatisticsByType(statTypes[i]);
                if (existing == null) {
                    // 如果记录不存在，创建新记录，初始值为0
                    Statistics stats = new Statistics(statTypes[i], 0L, descriptions[i]);
                    statisticsMapper.insertStatistics(stats);
                    log.info("初始化统计数据: {} (初始值: 0)", statTypes[i]);
                } else {
                    log.info("统计数据已存在: {} (当前值: {})", statTypes[i], existing.getStatValue());
                }
            }
            
            // 显示当前用户数量
            Long userCount = userMapper.getUserCount();
            log.info("当前用户表中有 {} 个用户", userCount != null ? userCount : 0);
            
        } catch (Exception e) {
            log.error("初始化统计数据失败", e);
        }
    }

    @Override
    public Statistics getStatisticsByType(String statType) {
        return statisticsMapper.getStatisticsByType(statType);
    }

    @Override
    public boolean updateStatistics(Statistics statistics) {
        try {
            int result = statisticsMapper.updateStatistics(statistics);
            return result > 0;
        } catch (Exception e) {
            log.error("更新统计数据失败", e);
            return false;
        }
    }
    
    @Override
    public Long getTrainingDataCount() {
        try {
            Long count = statisticsMapper.getTrainingDataCount();
            log.info("获取训练数据数量: {}", count);
            return count;
        } catch (Exception e) {
            log.error("获取训练数据数量失败", e);
            return 0L;
        }
    }
} 