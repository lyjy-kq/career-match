package org.paddleproject.paddle.controller;

import org.paddleproject.paddle.entity.JobInfo;
import org.paddleproject.paddle.entity.Result;
import org.paddleproject.paddle.service.JobService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/job")
@CrossOrigin(origins = "*")
public class JobController {
    @Autowired
    private JobService jobService;

    @GetMapping("/list")
    public Result<Map<String, Object>> getJobList(
        @RequestParam(defaultValue = "1") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(required = false) String job,
        @RequestParam(required = false) String company,
        @RequestParam(required = false) String desc,
        @RequestParam(required = false) String city,
        @RequestParam(required = false) String degree,
        @RequestParam(required = false) Integer experience,
        @RequestParam(required = false) Integer minSalary,
        @RequestParam(required = false) Integer maxSalary
    ) {
        int offset = (page - 1) * size;
        List<JobInfo> jobs = jobService.getJobList(job, company, desc, city, degree, experience, minSalary, maxSalary, size, offset);
        int total = jobService.getJobCount(job, company, desc, city, degree, experience, minSalary, maxSalary);
        Map<String, Object> result = new HashMap<>();
        result.put("data", jobs);
        result.put("total", total);
        return Result.success(result);
    }

    @PostMapping("/add")
    public Result<Integer> addJob(@RequestBody JobInfo jobInfo) {
        int result = jobService.addJob(jobInfo);
        if (result > 0) {
            return Result.success(result);
        } else {
            return Result.error("添加失败");
        }
    }

    @PostMapping("/bulk-insert")
    public Result<String> bulkInsertJobs(@RequestBody List<JobInfo> jobs) {
        try {
            jobService.bulkInsertJobs(jobs);

            new Thread(() -> {
                try {
                    // 【关键改动】指向您指定的 Anaconda 虚拟环境中的Python解释器
                    String pythonExecutable = "D:\\ANACONDA\\envs\\pipei\\python.exe";
                    String pythonScriptPath = "build_feature_store.py";
                    String modelsDirectoryPath = "E:\\SHUQISHIXUN\\model";

                    ProcessBuilder processBuilder = new ProcessBuilder(
                        pythonExecutable,
                        pythonScriptPath,
                        "--models-dir",
                        modelsDirectoryPath
                    );

                    processBuilder.directory(new File(System.getProperty("user.dir")));
                    processBuilder.redirectErrorStream(true);

                    System.out.println("正在执行命令: " + String.join(" ", processBuilder.command()));
                    Process process = processBuilder.start();

                    try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            System.out.println("Python脚本输出: " + line);
                        }
                    }

                    int exitCode = process.waitFor();
                    if (exitCode == 0) {
                        System.out.println("Python脚本成功执行。");
                    } else {
                        System.err.println("Python脚本执行失败，退出码: " + exitCode);
                    }

                } catch (IOException | InterruptedException e) {
                    e.printStackTrace();
                    System.err.println("调用Python脚本时发生错误: " + e.getMessage());
                }
            }).start();

            return Result.success("批量导入成功，后台正在处理特征...");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("批量导入失败: " + e.getMessage());
        }
    }
} 