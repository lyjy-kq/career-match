package org.paddleproject.paddle.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class MatchingService {

    private static final Logger log = LoggerFactory.getLogger(MatchingService.class);
    private static final String TASK_QUEUE_KEY = "queueOfText";
    private static final String PROGRESS_KEY_PREFIX = "progress:";
    private static final String RESULT_KEY_PREFIX = "result:";

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ResumeService resumeService;

    public String startMatchingTask(Map<String, Object> payload) {
        String requestCode = UUID.randomUUID().toString();
        try {
            Map<String, Object> taskPayload = new HashMap<>(payload);
            taskPayload.put("requestCode", requestCode);

            String taskJson = objectMapper.writeValueAsString(taskPayload);
            redisTemplate.opsForList().leftPush(TASK_QUEUE_KEY, taskJson);
            log.info("Task {} pushed to Redis queue.", requestCode);

            // Initialize status as a JSON String in Redis
            Map<String, Object> initialStatus = new HashMap<>();
            initialStatus.put("status", "任务已提交");
            initialStatus.put("progress", 0);
            String statusJson = objectMapper.writeValueAsString(initialStatus);
            redisTemplate.opsForValue().set(PROGRESS_KEY_PREFIX + requestCode, statusJson);

        } catch (JsonProcessingException e) {
            log.error("Error serializing task to JSON", e);
            throw new RuntimeException("Failed to serialize task", e);
        } catch (Exception e) {
            log.error("Error starting matching task", e);
            throw new RuntimeException("Failed to start matching task: " + e.getMessage(), e);
        }
        return requestCode;
    }

    public Map<String, Object> checkStatusAndGetResult(String requestCode) {
        String progressKey = PROGRESS_KEY_PREFIX + requestCode;
        String resultKey = RESULT_KEY_PREFIX + requestCode;

        try {
            String progressJson = redisTemplate.opsForValue().get(progressKey);
            if (progressJson == null) {
                return null; // Task not found
            }

            Map<String, Object> statusMap = objectMapper.readValue(progressJson, new TypeReference<>() {});
            Object progressObj = statusMap.get("progress");
            int progress = (progressObj instanceof Number) ? ((Number) progressObj).intValue() : Integer.parseInt(progressObj.toString());

            if (progress == 100) {
                String resultJson = redisTemplate.opsForValue().get(resultKey);
                if (resultJson != null) {
                    List<Map<String, Object>> resultData = objectMapper.readValue(resultJson, new TypeReference<>() {});
                    // 在这里调用验证服务
                    List<Map<String, Object>> validatedData = resumeService.filterAndSortJobInfo(resultData);
                    statusMap.put("data", validatedData);
                    log.info("原始匹配到 {} 个岗位, 验证后剩余 {} 个.", resultData.size(), validatedData.size());
                }
            }
            return statusMap;
        } catch (IOException e) {
            log.error("Error deserializing status or result for task {}", requestCode, e);
            return null;
        }
    }
} 