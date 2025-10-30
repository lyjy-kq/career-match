package org.paddleproject.paddle.mapper;

import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Mapper;
import org.paddleproject.paddle.entity.TaggedInformation;

import java.util.List;
import java.util.Map;

@Mapper
public interface TaggedInformationMapper {
    @MapKey("first")
    List<Map<String, Object>> getCountResult(TaggedInformation taggedInformation);

    @MapKey("first")
    List<Map<String, Object>> getAverageResult(TaggedInformation taggedInformation);
}
