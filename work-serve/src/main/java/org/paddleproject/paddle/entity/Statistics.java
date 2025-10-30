package org.paddleproject.paddle.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Statistics {
    private Integer id;
    private String statType; // 统计类型：page_views, registered_users, learning_samples, career_recommendations
    private Long statValue; // 统计数值
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private String description; // 统计描述
    
    public Statistics() {
    }
    
    public Statistics(String statType, Long statValue) {
        this.statType = statType;
        this.statValue = statValue;
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
    }
    
    public Statistics(String statType, Long statValue, String description) {
        this.statType = statType;
        this.statValue = statValue;
        this.description = description;
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
    }
} 