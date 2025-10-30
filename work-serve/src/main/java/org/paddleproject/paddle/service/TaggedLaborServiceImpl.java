package org.paddleproject.paddle.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.paddleproject.paddle.mapper.TaggedLaborMapper;
import org.paddleproject.paddle.config.TagMappingConfig;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class TaggedLaborServiceImpl implements TaggedLaborService {

    @Autowired
    private TaggedLaborMapper taggedLaborMapper;
    
    @Autowired
    private TagMappingConfig tagMappingConfig;

    @Override
    public List<Map<String, Object>> getSkillLaborData() {
        try {
            List<Map<String, Object>> rawData = taggedLaborMapper.getSkillLaborData();
            
            // 应用标签映射，将英文标签转换为中文显示名称
            List<Map<String, Object>> mappedData = rawData.stream()
                .map(item -> {
                    String originalName = (String) item.get("name");
                    String mappedName = tagMappingConfig.getSkillTagName(originalName);
                    
                    Map<String, Object> newItem = new java.util.HashMap<>(item);
                    newItem.put("name", mappedName);
                    newItem.put("originalName", originalName); // 保留原始名称，以防需要
                    return newItem;
                })
                .collect(Collectors.toList());
            
            log.info("获取能力要求数据成功，数据条数: {}", mappedData.size());
            return mappedData;
        } catch (Exception e) {
            log.error("获取能力要求数据失败", e);
            throw new RuntimeException("获取能力要求数据失败", e);
        }
    }

    @Override
    public List<Map<String, Object>> getDivideLaborData() {
        try {
            List<Map<String, Object>> rawData = taggedLaborMapper.getDivideLaborData();
            
            // 应用标签映射，将英文标签转换为中文显示名称
            List<Map<String, Object>> mappedData = rawData.stream()
                .map(item -> {
                    String originalName = (String) item.get("name");
                    String mappedName = tagMappingConfig.getDivideTagName(originalName);
                    
                    Map<String, Object> newItem = new java.util.HashMap<>(item);
                    newItem.put("name", mappedName);
                    newItem.put("originalName", originalName); // 保留原始名称，以防需要
                    return newItem;
                })
                .collect(Collectors.toList());
            
            log.info("获取职责要求数据成功，数据条数: {}", mappedData.size());
            return mappedData;
        } catch (Exception e) {
            log.error("获取职责要求数据失败", e);
            throw new RuntimeException("获取职责要求数据失败", e);
        }
    }
} 