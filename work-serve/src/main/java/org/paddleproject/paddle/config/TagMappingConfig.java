package org.paddleproject.paddle.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

@Component
public class TagMappingConfig {
    
    // 能力要求标签映射
    private Map<String, String> skillTagMapping = new HashMap<>();
    
    // 职责要求标签映射
    private Map<String, String> divideTagMapping = new HashMap<>();
    
    @PostConstruct
    public void init() {
        loadTagMappingFromProperties();
    }
    
    /**
     * 从properties文件加载标签映射配置
     */
    private void loadTagMappingFromProperties() {
        try {
            ClassPathResource resource = new ClassPathResource("tag-mapping.properties");
            Properties properties = new Properties();
            
            try (InputStream inputStream = resource.getInputStream();
                 InputStreamReader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8)) {
                properties.load(reader);
            }
            
            // 加载能力要求标签映射
            for (String key : properties.stringPropertyNames()) {
                if (key.startsWith("skill.")) {
                    String tag = key.substring(6); // 去掉"skill."前缀
                    String chineseName = properties.getProperty(key);
                    skillTagMapping.put(tag, chineseName);
                } else if (key.startsWith("divide.")) {
                    String tag = key.substring(7); // 去掉"divide."前缀
                    String chineseName = properties.getProperty(key);
                    divideTagMapping.put(tag, chineseName);
                }
            }
            
            System.out.println("标签映射配置加载成功:");
            System.out.println("能力要求映射: " + skillTagMapping);
            System.out.println("职责要求映射: " + divideTagMapping);
            
        } catch (IOException e) {
            System.err.println("加载标签映射配置文件失败，使用默认配置: " + e.getMessage());
            // 如果配置文件加载失败，使用默认配置
            loadDefaultMapping();
        }
    }
    
    /**
     * 加载默认的标签映射配置
     */
    private void loadDefaultMapping() {
        // 默认能力要求标签映射
        skillTagMapping.put("tool", "工具使用");
        skillTagMapping.put("others", "其他");
        skillTagMapping.put("experience", "从业经验");
        skillTagMapping.put("ability", "相关能力");
        skillTagMapping.put("work", "工作方法");
        skillTagMapping.put("knowledge", "相关知识");
        
        // 默认职责要求标签映射
        divideTagMapping.put("coding", "编码开发");
        divideTagMapping.put("design", "系统设计");
        divideTagMapping.put("requirement", "需求分析");
        divideTagMapping.put("maintenance", "系统维护");
        divideTagMapping.put("testing", "测试验证");
        divideTagMapping.put("others", "其他");
    }
    
    /**
     * 获取能力要求标签的中文名称
     * @param tag 英文标签
     * @return 中文名称，如果不存在映射则返回原标签
     */
    public String getSkillTagName(String tag) {
        return skillTagMapping.getOrDefault(tag, tag);
    }
    
    /**
     * 获取职责要求标签的中文名称
     * @param tag 英文标签
     * @return 中文名称，如果不存在映射则返回原标签
     */
    public String getDivideTagName(String tag) {
        return divideTagMapping.getOrDefault(tag, tag);
    }
    
    /**
     * 获取所有能力要求标签映射
     * @return 映射表
     */
    public Map<String, String> getSkillTagMapping() {
        return new HashMap<>(skillTagMapping);
    }
    
    /**
     * 获取所有职责要求标签映射
     * @return 映射表
     */
    public Map<String, String> getDivideTagMapping() {
        return new HashMap<>(divideTagMapping);
    }
    
    /**
     * 动态添加能力要求标签映射
     * @param tag 英文标签
     * @param chineseName 中文名称
     */
    public void addSkillTagMapping(String tag, String chineseName) {
        skillTagMapping.put(tag, chineseName);
    }
    
    /**
     * 动态添加职责要求标签映射
     * @param tag 英文标签
     * @param chineseName 中文名称
     */
    public void addDivideTagMapping(String tag, String chineseName) {
        divideTagMapping.put(tag, chineseName);
    }
} 