package org.paddleproject.paddle.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.paddleproject.paddle.entity.taggedLabor;

import java.util.List;
import java.util.Map;

@Mapper
public interface TaggedLaborMapper {
    
    /**
     * 获取能力要求数据（skill_labor表）
     * @return 能力要求统计数据
     */
    List<Map<String, Object>> getSkillLaborData();
    
    /**
     * 获取职责要求数据（divide_labor表）
     * @return 职责要求统计数据
     */
    List<Map<String, Object>> getDivideLaborData();
} 