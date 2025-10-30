package org.paddleproject.paddle.service;


import org.paddleproject.paddle.entity.Charts;
import org.paddleproject.paddle.entity.TaggedInformation;

import java.util.List;
import java.util.Map;

public interface TaggedInformationService {
    List<Map<String, Object>> getChart(TaggedInformation taggedInformation);
}
