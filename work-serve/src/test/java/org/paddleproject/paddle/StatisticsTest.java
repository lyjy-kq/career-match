//package org.paddleproject.paddle;
//
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.paddleproject.paddle.service.StatisticsService;
//import org.paddleproject.paddle.entity.Statistics;
//
//import java.util.Map;
//
//@SpringBootTest
//public class StatisticsTest {
//
//    @Autowired
//    private StatisticsService statisticsService;
//
//    @Test
//    public void testStatisticsOperations() {
//        // 测试初始化统计数据
//        statisticsService.initializeStatistics();
//        System.out.println("统计数据初始化完成");
//
//        // 测试增加各种统计数据
//        statisticsService.incrementPageViews();
//        // 注意：注册用户数量是实时从用户表读取的，不需要增量方法
//        statisticsService.incrementLearningSamples();
//        statisticsService.incrementCareerRecommendations();
//        System.out.println("统计数据增加完成");
//
//        // 测试获取首页统计数据
//        Map<String, Long> homeStats = statisticsService.getHomePageStatistics();
//        System.out.println("首页统计数据: " + homeStats);
//
//        // 测试获取特定类型统计数据
//        Statistics pageViews = statisticsService.getStatisticsByType("page_views");
//        if (pageViews != null) {
//            System.out.println("访问量统计: " + pageViews.getStatValue());
//        }
//
//        System.out.println("统计功能测试完成");
//    }
//}