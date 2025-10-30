package org.paddleproject.paddle.service.impl;

import org.paddleproject.paddle.entity.JobInfo;
import org.paddleproject.paddle.mapper.JobMapper;
import org.paddleproject.paddle.service.JobService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class JobServiceImpl implements JobService {
    @Autowired
    private JobMapper jobMapper;

    @Override
    public List<JobInfo> getJobList(String job, String company, String desc, String city, String degree, Integer experience, Integer minSalary, Integer maxSalary, int limit, int offset) {
        return jobMapper.getJobList(job, company, desc, city, degree, experience, minSalary, maxSalary, limit, offset);
    }

    @Override
    public int getJobCount(String job, String company, String desc, String city, String degree, Integer experience, Integer minSalary, Integer maxSalary) {
        return jobMapper.getJobCount(job, company, desc, city, degree, experience, minSalary, maxSalary);
    }

    @Override
    public int addJob(JobInfo jobInfo) {
        return jobMapper.addJob(jobInfo);
    }

    @Override
    @Transactional
    public void bulkInsertJobs(List<JobInfo> jobs) {
        // 先删除所有旧的职位数据
        jobMapper.deleteAllJobs();

        // 然后插入所有新的职位数据
        for (JobInfo job : jobs) {
            jobMapper.addJob(job);
        }
    }
} 