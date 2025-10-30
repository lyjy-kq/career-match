package org.paddleproject.paddle.service;

import org.paddleproject.paddle.entity.CompanyMajor;
import org.paddleproject.paddle.entity.Sentence;
import org.paddleproject.paddle.mapper.DescriptionMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DescriptionService {
    @Autowired
    DescriptionMapper descriptionMapper;

    public List<Sentence> getDescription(){
        return descriptionMapper.getSentence();
    }

    public List<Sentence> getCompanyDescription(int type){
        return descriptionMapper.getCompanySentence(type);
    }

    public Map<String, Integer> getCompanyMajor(String companyName) {
        String chaxunName;
        if ("华为".equals(companyName)) {
            chaxunName = "huawei";
        } else if ("腾讯".equals(companyName)) {
            chaxunName = "tencent";
        } else if ("阿里巴巴".equals(companyName)) {
            chaxunName = "alibaba";
        }else if ("招商银行".equals(companyName)) {
            chaxunName = "zhaoshangbank";
        }else if ("恒瑞医药".equals(companyName)) {
            chaxunName = "hengrui_medicine";
        }else if ("迈瑞医疗".equals(companyName)) {
            chaxunName = "mairui_medicine";
        }else if ("生物康德".equals(companyName)) {
            chaxunName = "kangde_medicine";
        }else{
            chaxunName = "yaomin_medicine";
        }
        // 从数据库中获取查询结果
        List<CompanyMajor> queryResult = descriptionMapper.getCompanyMajor(chaxunName);

        // 用于存储最终结果
        Map<String, Integer> resultMap = new HashMap<>();

        // 遍历查询结果并将其转换为 Map<String, Integer>
        for (CompanyMajor companyMajor : queryResult) {
            resultMap.put(companyMajor.getFieldName(), companyMajor.getDataCount());
        }

        return resultMap;
    }

}
