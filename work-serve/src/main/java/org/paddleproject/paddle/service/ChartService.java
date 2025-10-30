package org.paddleproject.paddle.service;

import org.paddleproject.paddle.entity.Charts;

import java.util.List;
import java.util.Map;

public interface ChartService {
    List<Charts> DisplayQualificationTotalChart();
    List<Charts> DisplayExperienceTotalChart();

    Charts DisplayEnterpriseNatureChart();
    Charts DisplayFieldChart();

    Charts DisplayTwo(String chartName);
    Charts DisplayProvinceChart(String province);

    Map<String,Integer> DisplayProvinceAvgChart();
    Map<String,Integer> DisplayAdditionChart(String name);
}
