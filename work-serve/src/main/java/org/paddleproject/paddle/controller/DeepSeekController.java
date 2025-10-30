package org.paddleproject.paddle.controller;

// 导入Spring框架相关类
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
// 导入Java集合类
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * DeepSeek AI接口控制器
 * 负责处理与DeepSeek AI服务的交互，提供职业分析功能
 */
@RestController
@RequestMapping("/api/deepseek")
public class DeepSeekController {
    
    /**
     * DeepSeek API密钥
     * 从配置文件中读取，如果没有配置则使用默认值
     */
    @Value("${deepseek.api.key:sk-c0f7f09b1ee045569b67666da4662985}")
    private String DEEPSEEK_API_KEY;
    
    /**
     * DeepSeek API端点URL
     * 用于发送聊天完成请求
     */
    private static final String DEEPSEEK_API_URL = "https://api.deepseek.com/v1/chat/completions";

    /**
     * HTTP客户端工具
     * 用于发送HTTP请求到DeepSeek API
     */
    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * 分析求职者简历与岗位描述的匹配度
     * 调用DeepSeek AI生成职业差距分析报告
     * 
     * @param payload 包含简历和岗位描述的请求体
     * @return 分析结果，包含成功状态和分析报告或错误信息
     */
    @PostMapping("/analyze")
    public Map<String, Object> analyze(@RequestBody Map<String, String> payload) {
        // 从请求体中提取简历内容和岗位描述
        String resume = payload.getOrDefault("resume", "");
        String jobDesc = payload.getOrDefault("jobDesc", "");
        
        // 构建AI分析提示词
        // 明确告诉AI要分析的内容和输出要求
        String prompt = "请分析以下求职者简历与岗位描述，指出求职者还需要提升或学习的技能、经验或知识点，并给出具体建议。\n\n" +
                "【求职者简历】:\n" + resume + "\n\n" +
                "【岗位描述】:\n" + jobDesc + "\n\n" +
                "请用简明扼要的中文输出分析报告。";

        // 设置HTTP请求头
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);  // 设置内容类型为JSON
        headers.setBearerAuth(DEEPSEEK_API_KEY);            // 设置Bearer Token认证

        // 构建请求体
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", "deepseek-chat");  // 指定使用的AI模型
        
        // 构建对话消息数组
        List<Map<String, String>> messages = List.of(
                // 系统消息：定义AI的角色和专业领域
                Map.of("role", "system", "content", "你是一个专业的职业差距分析专家。"),
                // 用户消息：具体的分析请求
                Map.of("role", "user", "content", prompt)
        );
        requestBody.put("messages", messages);

        // 设置AI模型参数
        requestBody.put("temperature", 0.3);    // 温度参数：控制输出随机性，0.3表示较低随机性，输出更确定性
        requestBody.put("max_tokens", 2000);    // 最大输出token数：限制分析报告的长度

        // 创建HTTP请求实体，包含请求体和请求头
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
        
        try {
            // 发送POST请求到DeepSeek API
            ResponseEntity<Map> response = restTemplate.exchange(DEEPSEEK_API_URL, HttpMethod.POST, entity, Map.class);
            
            // 检查响应状态和内容
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                // 从响应中提取choices数组（AI的回复选项）
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> choices = (List<Map<String, Object>>) response.getBody().get("choices");
                
                // 检查是否有有效的回复
                if (choices != null && !choices.isEmpty()) {
                    // 获取第一个选择中的message内容
                    @SuppressWarnings("unchecked")
                    Map<String, String> message = (Map<String, String>) choices.get(0).get("message");
                    
                    // 返回成功结果：包含分析报告
                    return Map.of("success", true, "report", message.get("content"));
                }
            }
            
            // 如果响应格式不正确，返回错误信息
            return Map.of("success", false, "error", "AI服务返回内容格式不正确");
            
        } catch (Exception e) {
            // 捕获所有异常（网络错误、API错误等）
            // 返回统一的错误格式，包含具体错误信息
            return Map.of("success", false, "error", "调用AI服务失败: " + e.getMessage());
        }
    }
} 