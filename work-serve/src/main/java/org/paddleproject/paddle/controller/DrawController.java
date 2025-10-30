package org.paddleproject.paddle.controller;

import lombok.extern.slf4j.Slf4j;
import org.paddleproject.paddle.entity.Result;
import org.paddleproject.paddle.service.TaggedLaborService;
import org.paddleproject.paddle.config.TagMappingConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@CrossOrigin(origins="*")
@RestController
@RequestMapping("/draw")
public class DrawController {

    @Autowired
    private TaggedLaborService taggedLaborService;
    
    @Autowired
    private TagMappingConfig tagMappingConfig;

    /**
     * 获取能力要求数据（饼图1）
     * @return 能力要求统计数据
     */
    @GetMapping("/pie1")
    public Result getSkillLaborData() {
        try {
            List<Map<String, Object>> data = taggedLaborService.getSkillLaborData();
            log.info("获取能力要求数据成功，数据条数: {}", data.size());
            return Result.success(data);
        } catch (Exception e) {
            log.error("获取能力要求数据失败", e);
            return Result.error("获取能力要求数据失败: " + e.getMessage());
        }
    }

    /**
     * 获取职责要求数据（饼图2）
     * @return 职责要求统计数据
     */
    @GetMapping("/pie2")
    public Result getDivideLaborData() {
        try {
            List<Map<String, Object>> data = taggedLaborService.getDivideLaborData();
            log.info("获取职责要求数据成功，数据条数: {}", data.size());
            return Result.success(data);
        } catch (Exception e) {
            log.error("获取职责要求数据失败", e);
            return Result.error("获取职责要求数据失败: " + e.getMessage());
        }
    }

    /**
     * 获取所有绘图数据（能力要求和职责要求）
     * @return 包含两种数据的Map
     */
    @GetMapping("")
    public Result getAllDrawData() {
        try {
            Map<String, Object> result = new HashMap<>();
            
            List<Map<String, Object>> skillData = taggedLaborService.getSkillLaborData();
            List<Map<String, Object>> divideData = taggedLaborService.getDivideLaborData();
            
            result.put("skillData", skillData);
            result.put("divideData", divideData);
            
            log.info("获取所有绘图数据成功，能力要求数据条数: {}, 职责要求数据条数: {}", 
                    skillData.size(), divideData.size());
            
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取所有绘图数据失败", e);
            return Result.error("获取所有绘图数据失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取标签映射配置
     * @return 当前的标签映射配置
     */
    @GetMapping("/mapping")
    public Result getTagMapping() {
        try {
            Map<String, Object> result = new HashMap<>();
            result.put("skillMapping", tagMappingConfig.getSkillTagMapping());
            result.put("divideMapping", tagMappingConfig.getDivideTagMapping());
            
            log.info("获取标签映射配置成功");
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取标签映射配置失败", e);
            return Result.error("获取标签映射配置失败: " + e.getMessage());
        }
    }
    
    /**
     * 动态添加标签映射
     * @param type 类型：skill或divide
     * @param tag 英文标签
     * @param chineseName 中文名称
     * @return 操作结果
     */
    @PostMapping("/mapping")
    public Result addTagMapping(@RequestParam String type, 
                               @RequestParam String tag, 
                               @RequestParam String chineseName) {
        try {
            if ("skill".equals(type)) {
                tagMappingConfig.addSkillTagMapping(tag, chineseName);
                log.info("添加能力要求标签映射: {} -> {}", tag, chineseName);
            } else if ("divide".equals(type)) {
                tagMappingConfig.addDivideTagMapping(tag, chineseName);
                log.info("添加职责要求标签映射: {} -> {}", tag, chineseName);
            } else {
                return Result.error("无效的类型，必须是skill或divide");
            }
            
            return Result.success("标签映射添加成功");
        } catch (Exception e) {
            log.error("添加标签映射失败", e);
            return Result.error("添加标签映射失败: " + e.getMessage());
        }
    }
}
