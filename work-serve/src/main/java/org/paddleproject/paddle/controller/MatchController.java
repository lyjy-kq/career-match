package org.paddleproject.paddle.controller;

import org.paddleproject.paddle.entity.Result;
import org.paddleproject.paddle.service.MatchingService;
import org.paddleproject.paddle.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/match")
public class MatchController {

    @Autowired
    private MatchingService matchingService;

    @Autowired
    private StatisticsService statisticsService;

    @PostMapping("/start")
    public Result startMatching(@RequestBody Map<String, Object> payload) {
        try {
            String requestCode = matchingService.startMatchingTask(payload);
            // 新增：每次匹配任务提交时递增职业推荐数量
            statisticsService.incrementCareerRecommendations();
            Map<String, Object> response = new java.util.HashMap<>();
            response.put("status", "success");
            response.put("message", "任务已成功提交");
            response.put("requestCode", requestCode);
            return Result.success(response);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("任务提交失败: " + e.getMessage());
        }
    }

    @GetMapping("/status/{requestCode}")
    public ResponseEntity<Map<String, Object>> getStatus(@PathVariable String requestCode) {
        Map<String, Object> statusMap = matchingService.checkStatusAndGetResult(requestCode);
        Map<String, Object> response = new HashMap<>();

        if (statusMap == null) {
            response.put("code", -1);
            response.put("message", "未找到任务或任务已过期");
            return ResponseEntity.ok(response);
        }

        Object progressObj = statusMap.get("progress");
        int progress = (progressObj instanceof Number) ? ((Number) progressObj).intValue() : Integer.parseInt(progressObj.toString());

        if (progress == 100) {
            response.put("code", 0);
            response.put("data", statusMap.get("data"));
        } else if (progress < 0) {
            response.put("code", -1);
            response.put("message", statusMap.get("status"));
        } else {
            response.put("code", 1);
            response.put("message", "处理中");
            response.put("progress", progress);
        }
        
        return ResponseEntity.ok(response);
    }
} 