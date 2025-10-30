package org.paddleproject.paddle;

import org.paddleproject.paddle.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
public class PaddleApplication implements CommandLineRunner {

    @Autowired
    private StatisticsService statisticsService;

    public static void main(String[] args) {
        SpringApplication.run(PaddleApplication.class, args);
    }

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Override
    public void run(String... args) throws Exception {
        // 应用启动时初始化统计数据（只创建不存在的记录，不覆盖现有数据）
        statisticsService.initializeStatistics();
        System.out.println("统计数据初始化完成 - 保持现有真实数据不变");
    }
}
