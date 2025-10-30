package org.paddleproject.paddle.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.paddleproject.paddle.entity.CompanyMajor;
import org.paddleproject.paddle.entity.Sentence;

import java.util.List;
import java.util.Map;

@Mapper
public interface DescriptionMapper {
    List<Sentence> getSentence();

    List<Sentence> getCompanySentence(int type);

    List<CompanyMajor> getCompanyMajor(String chaxunName);
}
