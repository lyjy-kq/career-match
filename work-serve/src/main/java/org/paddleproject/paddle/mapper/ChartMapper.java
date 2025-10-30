package org.paddleproject.paddle.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.paddleproject.paddle.entity.Charts;

import java.util.List;
import java.util.Map;

@Mapper
public interface ChartMapper {
    void insertChart(Charts charts);

    void insertCharts(List<Charts> charts);

    void updateChart(Charts charts);

    Charts getByProvince(String name);

    void updateCharts(List<Charts> charts);

    Charts getChart(String chartName);
    Charts getClassifiedChart(String chartName,String classification);

    List<Charts> getCharts(String chartName);

    @Select("select count(*) from tagged_information where work_experience=#{i}")
    Integer getWorkExperienceCount(int i);

    @Select("select count(*) from tagged_information where salary=#{i}")
    Integer getSalaryCount(int i);

    List<Map<String, Object>> getSalaryByEducation();

    List<Map<String, Object>> getSalaryByExperience();
}
