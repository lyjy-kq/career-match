package org.paddleproject.paddle.controller;


import org.paddleproject.paddle.entity.RecruitmentInformation;
import org.paddleproject.paddle.entity.Result;
import org.paddleproject.paddle.service.ChartService;
import org.paddleproject.paddle.service.ChartServiceImplement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
public class DataAdminController {
    @Autowired
    ChartServiceImplement chartService;

    @PostMapping("/admin/addData")
    public Result getData(@RequestBody List<RecruitmentInformation> Ri){
        return null;
    }

    @PostMapping("/api/update-jobs")
    @ResponseBody
    public Result updateJobs() {
        try {
            // 调用自动化脚本（假设脚本名为boss_auto_update.py，已配置好Python环境）
            ProcessBuilder pb = new ProcessBuilder("python", "boss_auto_update.py");
            pb.redirectErrorStream(true);
            Process process = pb.start();
            int exitCode = process.waitFor();
            if (exitCode == 0) {
                return Result.success("数据更新任务已完成");
            } else {
                return Result.error("自动化脚本执行失败，exitCode=" + exitCode);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("自动化脚本执行异常: " + e.getMessage());
        }
    }
}
