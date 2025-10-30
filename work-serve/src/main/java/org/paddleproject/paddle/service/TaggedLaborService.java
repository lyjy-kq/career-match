package org.paddleproject.paddle.service;

import java.util.List;
import java.util.Map;

public interface TaggedLaborService {
    
    /**
     * 获取能力要求数据
     * @return 能力要求统计数据
     */
    List<Map<String, Object>> getSkillLaborData();
    
    /**
     * 获取职责要求数据
     * @return 职责要求统计数据
     */
    List<Map<String, Object>> getDivideLaborData();
} 