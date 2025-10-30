package org.paddleproject.paddle.service;

import org.paddleproject.paddle.entity.JobInfo;
import java.util.List;
 
public interface JobService {
    List<JobInfo> getJobList(String job, String company, String desc, String city, String degree, Integer experience, Integer minSalary, Integer maxSalary, int limit, int offset);
    int getJobCount(String job, String company, String desc, String city, String degree, Integer experience, Integer minSalary, Integer maxSalary);
    int addJob(JobInfo jobInfo);
    void bulkInsertJobs(List<JobInfo> jobs);
} 