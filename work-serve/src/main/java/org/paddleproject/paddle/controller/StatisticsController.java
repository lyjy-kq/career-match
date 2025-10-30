package org.paddleproject.paddle.controller;

import lombok.extern.slf4j.Slf4j;
import org.paddleproject.paddle.entity.Result;
import org.paddleproject.paddle.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@CrossOrigin(origins="*")
@RestController
@RequestMapping("/statistics")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    /**
     * 获取首页统计数据
     */
    @GetMapping("/home")
    public Result getHomePageStatistics() {
        try {
            Map<String, Long> stats = statisticsService.getHomePageStatistics();
            log.info("获取首页统计数据: {}", stats);
            return Result.success(stats);
        } catch (Exception e) {
            log.error("获取首页统计数据失败", e);
            return Result.error("获取统计数据失败");
        }
    }

    /**
     * 增加访问量
     */
    @PostMapping("/increment/page-views")
    public Result incrementPageViews() {
        try {
            statisticsService.incrementPageViews();
            return Result.success("访问量增加成功");
        } catch (Exception e) {
            log.error("增加访问量失败", e);
            return Result.error("增加访问量失败");
        }
    }

    /**
     * 增加学习样本量
     */
    @PostMapping("/increment/learning-samples")
    public Result incrementLearningSamples() {
        try {
            statisticsService.incrementLearningSamples();
            return Result.success("学习样本量增加成功");
        } catch (Exception e) {
            log.error("增加学习样本量失败", e);
            return Result.error("增加学习样本量失败");
        }
    }

    /**
     * 增加职业推荐数量
     */
    @PostMapping("/increment/career-recommendations")
    public Result incrementCareerRecommendations() {
        try {
            statisticsService.incrementCareerRecommendations();
            return Result.success("职业推荐数量增加成功");
        } catch (Exception e) {
            log.error("增加职业推荐数量失败", e);
            return Result.error("增加职业推荐数量失败");
        }
    }

    /**
     * 获取训练数据数量
     */
    @GetMapping("/training-data-count")
    public Result getTrainingDataCount() {
        try {
            Long count = statisticsService.getTrainingDataCount();
            log.info("获取训练数据数量: {}", count);
            return Result.success(count);
        } catch (Exception e) {
            log.error("获取训练数据数量失败", e);
            return Result.error("获取训练数据数量失败");
        }
    }

    /**
     * 初始化统计数据
     */
    @PostMapping("/initialize")
    public Result initializeStatistics() {
        try {
            statisticsService.initializeStatistics();
            return Result.success("统计数据初始化成功");
        } catch (Exception e) {
            log.error("初始化统计数据失败", e);
            return Result.error("初始化统计数据失败");
        }
    }
} 