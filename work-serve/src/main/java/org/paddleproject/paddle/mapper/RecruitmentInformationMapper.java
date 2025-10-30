package org.paddleproject.paddle.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.paddleproject.paddle.entity.Recruitment;
import org.paddleproject.paddle.entity.RecruitmentInformation;

import java.util.List;

@Mapper
public interface RecruitmentInformationMapper {
    //用于更新数据（自动跳过重复数据，记得设定主键(但是好像没必要再这里调用)
    void insertInformation(List<RecruitmentInformation> list);

    List<Recruitment> getInformation(List<Integer> ids);
}
