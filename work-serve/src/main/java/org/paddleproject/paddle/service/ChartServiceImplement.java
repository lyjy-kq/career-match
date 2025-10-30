package org.paddleproject.paddle.service;

import org.paddleproject.paddle.entity.Charts;
import org.paddleproject.paddle.mapper.ChartMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ChartServiceImplement implements ChartService {
    @Autowired
    private ChartMapper chartMapper;

    @Override
    public Charts DisplayEnterpriseNatureChart() {
        return chartMapper.getChart("企业性质");
    }

    @Override
    public Charts DisplayTwo(String chartName) {
        return chartMapper.getChart(chartName);
    }

    @Override
    public Charts DisplayFieldChart() {
        return chartMapper.getChart("所属领域");
    }

    @Override
    public List<Charts> DisplayQualificationTotalChart() {
        return chartMapper.getCharts("学历分布及对应薪资分布");
    }

    @Override
    public List<Charts> DisplayExperienceTotalChart() {
        return chartMapper.getCharts("经验分布及对应薪资分布");
    }

    @Override
    public Charts DisplayProvinceChart(String province) {
        return chartMapper.getByProvince(province);
    }

    @Override
    public Map<String, Integer> DisplayProvinceAvgChart() {
        List<Charts> re = chartMapper.getCharts("地区分布及对应薪资分布");
        Map<String, Integer> provinceAvg = new HashMap<>();
        for (Charts chart : re) {
            // 将 classification 作为 key，addition 作为 value 插入 Map
            provinceAvg.put(chart.getClassification(), chart.getAddition());
        }
        return provinceAvg;
    }

    @Override
    public Map<String, Integer> DisplayAdditionChart(String name) {
        List<Charts> re = chartMapper.getCharts(name);
        Map<String, Integer> chartData = new HashMap<>();
        for (Charts chart : re) {
            // 将 classification 作为 key，addition 作为 value 插入 Map
            chartData.put(chart.getClassification(), chart.getAddition());
        }
        return chartData;
    }

    public List<Map<String, Object>> getSalaryByEducation() {
        return chartMapper.getSalaryByEducation();
    }

    public List<Map<String, Object>> getSalaryByExperience() {
        return chartMapper.getSalaryByExperience();
    }
}