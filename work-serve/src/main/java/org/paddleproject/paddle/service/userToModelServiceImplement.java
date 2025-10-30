package org.paddleproject.paddle.service;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.paddleproject.paddle.entity.Dialog;
import org.paddleproject.paddle.entity.Recruitment;
import org.paddleproject.paddle.entity.RecruitmentInformation;
import org.paddleproject.paddle.mapper.RecruitmentInformationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class userToModelServiceImplement {
    private static final Iterable<? extends Long> TIME_INTERVALS = Arrays.asList(1000L, 1250L, 1250L,1250L,250L,1000L,250L,250L,250L,250L,1000L,250L,250L,250L,250L,1000L,250L,250L,250L,250L,1000L,250L,250L,250L,250L
            ,1000L,250L,250L,250L,250L);
    @Autowired
    private RedisTemplate<String,Object> redisTemplate;

    @Autowired
    private RecruitmentInformationMapper recruitmentInformationMapper;
    private static final short MAX_SIZE = 10;

    @Value("${request.queue}")
    private String REQUEST_QUEUE;

    public String getSuggest(Dialog dialog) throws Exception {
//    public String getSuggest(String text) throws Exception {
        //step 1. Is the queue overrun
        if(Boolean.TRUE.equals(redisTemplate.hasKey(REQUEST_QUEUE))&&redisTemplate.opsForList().size(REQUEST_QUEUE) > MAX_SIZE) {
                log.error("请求队列已满");
                throw new Exception("系统繁忙，请稍后再试");
        }
        Map<String, Object> texts = new HashMap<>();
        String requestCode = UUID.randomUUID().toString();
        texts.put("requestCode", requestCode);
        texts.put("content", dialog.getText());
        
        // 支持多城市选择
        List<String> allLocations = dialog.getAllLocations();
        if (!allLocations.isEmpty()) {
            texts.put("locations", allLocations);  // 新的多城市字段
            texts.put("location", allLocations.get(0));  // 保持向后兼容
        } else {
            texts.put("location", dialog.getLocation());  // 兼容旧版本
        }
        
        texts.put("minSalary", dialog.getMinSalary());
        texts.put("maxSalary", dialog.getMaxSalary());

        log.info("texts"+texts);

        redisTemplate.opsForList().leftPush(REQUEST_QUEUE, JSON.toJSONString(texts));
        redisTemplate.expire(REQUEST_QUEUE, 1, TimeUnit.MINUTES);
        //step 3. Get the result
        for(long interval:TIME_INTERVALS){
            try {
                Thread.sleep(interval);
            } catch (InterruptedException e) {
                log.error("userToModelServiceImplement: detect service thread error");
            }
            String consultResult = (String) redisTemplate.opsForValue().get(requestCode);

            if (consultResult != null) {
                redisTemplate.delete(requestCode);
                return   processResult(consultResult);
            }
        }
        throw new Exception("处理超时，请重试");
    }

    private String processResult(String consultResult){
        log.info("consultResult:"+consultResult);
        // 解析 JSON
        JSONObject jsonObject = JSONObject.parseObject(consultResult);
        String tag = jsonObject.getString("status");
        if(!tag.trim().equals("success"))
            return null;
        // 将字符串转换为 JSONArray
        String ids =jsonObject.getString("ids").trim();
        ids = ids.replace('[',' ').trim();
        ids = ids.replace(']',' ').trim();
        List<Integer> c = getArray(ids);
        System.out.println(c);
        List<Recruitment> re = recruitmentInformationMapper.getInformation(c);
        jsonObject.remove("ids");
        jsonObject.put("result",re);
        return jsonObject.toJSONString();
    }
    private List<Integer> getArray(String numbers){
        String[] numberStrings = numbers.split(",");

        // 创建一个 List 用于存储整数
        List<Integer> numberList = new ArrayList<>();

        // 遍历分隔后的字符串数组，将每个字符串转为整数并添加到 List 中
        for (String numStr : numberStrings) {
            // 去掉前后的空格并转换为 Integer
            numberList.add(Integer.parseInt(numStr.trim()));
        }
        return numberList;
    }
}
