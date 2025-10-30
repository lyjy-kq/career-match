package org.paddleproject.paddle.controller;

import lombok.extern.slf4j.Slf4j;
import org.paddleproject.paddle.entity.Dialog;
import org.paddleproject.paddle.entity.Result;
import org.paddleproject.paddle.service.StatisticsService;
import org.paddleproject.paddle.service.userToModelServiceImplement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Objects;

@Slf4j
@CrossOrigin(origins="*")
@RestController
public class DialogController {
    @Autowired
    userToModelServiceImplement userToModelServiceImplement;
    
    @Autowired
    StatisticsService statisticsService;
    
    @PostMapping("/advice")
    public Result getSuggest(@RequestBody Dialog dialog) throws Exception {

        log.info(LocalDateTime.now()+" DialogController: getSuggest "+dialog);
        if(Objects.equals(dialog.getText(), ""))
            return Result.error("文本不能为空");
        
        // 每次点击发送就增加职业推荐数量统计
        try {
            statisticsService.incrementCareerRecommendations();
            log.info("职业推荐数量统计增加成功");
        } catch (Exception e) {
            log.error("增加职业推荐数量统计失败: " + e.getMessage());
        }
        
        String result = userToModelServiceImplement.getSuggest(dialog);
//        String result = userToModelServiceImplement.getSuggest(dialog.getText());
        if(result!=null) {
            log.info("result:" + result);
            return Result.success(result);
        }
        else return Result.error("消息无效或无匹配结果");
    }
}
