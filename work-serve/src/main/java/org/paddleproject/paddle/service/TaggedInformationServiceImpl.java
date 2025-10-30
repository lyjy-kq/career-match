package org.paddleproject.paddle.service;

import lombok.extern.slf4j.Slf4j;
import org.paddleproject.paddle.entity.Charts;
import org.paddleproject.paddle.entity.TaggedInformation;
import org.paddleproject.paddle.mapper.TaggedInformationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class TaggedInformationServiceImpl implements TaggedInformationService{
    @Autowired
    TaggedInformationMapper taggedInformationMapper;
    @Override
    public List<Map<String, Object>> getChart(TaggedInformation taggedInformation){
        List<Map<String, Object>> curr;
        if(taggedInformation.getActual_salary()==0)
            curr = taggedInformationMapper.getAverageResult(taggedInformation);
        else curr = taggedInformationMapper.getCountResult(taggedInformation);
        List<Map<String, Object>> newList = new ArrayList<>();
        if(taggedInformation.getSixNum()==0||taggedInformation.getFiveNum()==0){
            for (Map<String, Object> item : curr) {
                for (Map.Entry<String, Object> entry : item.entrySet()) {
                    String key = entry.getKey();
                    Object value = entry.getValue();
                    if (!key.equals("result")) {
                        Map<String, Object> newMap = new HashMap<>();
                        newMap.put("x", key);
                        newMap.put("result", value);
                        newList.add(newMap);
                    }
                }
            }
            return newList;
        }
       return curr;
    }
}
