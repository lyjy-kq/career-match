package org.paddleproject.paddle.controller;

import lombok.extern.slf4j.Slf4j;
import org.paddleproject.paddle.entity.Recruitment;
import org.paddleproject.paddle.entity.Result;
import org.paddleproject.paddle.entity.Sentence;
import org.paddleproject.paddle.entity.TaggedInformation;
import org.paddleproject.paddle.service.ChartServiceImplement;
import org.paddleproject.paddle.service.DescriptionService;
import org.paddleproject.paddle.service.TaggedInformationServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@CrossOrigin(origins="*")
@RestController
public class DisplayController {
    @Autowired
    ChartServiceImplement chartServiceImplement;
    @Autowired
    TaggedInformationServiceImpl taggedInformationService;

    @Autowired
    DescriptionService descriptionService;


    @PostMapping("/all")
    public Result getGraph(@RequestBody TaggedInformation tag){
        log.info(LocalDateTime.now()+"getGraph  :"+tag);
        log.info("这里调用了all接口");
        return Result.success(taggedInformationService.getChart(tag));
    }
    @GetMapping("/getDescription")
    public Result getGraph(){
        log.info("这里调用了/getDescription接口");
        List<Sentence> re = descriptionService.getDescription();
        if(re==null)
            return Result.error("数据返回失败");
        log.info(re.toString());
        return Result.success(re);
    }

    @PostMapping("/companydescription")
    public Result companyDescription(@RequestParam int type){
        log.info("这里调用了/companydescription接口");
        log.info(LocalDateTime.now()+"getGraph  :"+type);
        List<Sentence> re = descriptionService.getCompanyDescription(type);
        if(re==null)
            return Result.error("数据返回失败");
        log.info(re.toString());
        return Result.success(re);
    }

    @PostMapping("/companyMajor")
    public Result companyMajor(@RequestBody Recruitment re){
        log.info("这里调用了fieldName分类接口:"+re.getCompany());
        Map<String, Integer> resultMap =descriptionService.getCompanyMajor(re.getCompany());
        return Result.success(resultMap);
    }

    @GetMapping("/charts/salary-by-education")
    public Result getSalaryByEducation() {
        log.info("请求薪资与学历关系图表数据");
        try {
            List<Map<String, Object>> data = chartServiceImplement.getSalaryByEducation();
            return Result.success(data);
        } catch (Exception e) {
            log.error("获取薪资与学历关系数据失败", e);
            return Result.error("获取图表数据失败: " + e.getMessage());
        }
    }

    @GetMapping("/charts/salary-by-experience")
    public Result getSalaryByExperience() {
        log.info("请求薪资与工作经验关系图表数据");
        try {
            List<Map<String, Object>> data = chartServiceImplement.getSalaryByExperience();
            return Result.success(data);
        } catch (Exception e) {
            log.error("获取薪资与工作经验关系数据失败", e);
            return Result.error("获取图表数据失败: " + e.getMessage());
        }
    }
}
