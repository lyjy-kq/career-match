package org.paddleproject.paddle.service;

import org.paddleproject.paddle.entity.Resume;
import org.paddleproject.paddle.entity.JobInfo;
import java.util.List;
import java.util.Map;

public interface ResumeService {
    
    Resume getResumeByUserId(Integer userId);
    
    boolean createResume(Resume resume);
    
    boolean updateResume(Resume resume);
    
    boolean deleteResume(Integer userId);


    List<JobInfo> getJobList(String job, String company, String desc, String city, String degree, Integer experience, Integer minSalary, Integer maxSalary, int size, int offset);

    boolean updateAvatar(Integer userId, String avatar);



    int getJobCount(String job, String company, String desc, String city, String degree, Integer experience, Integer minSalary, Integer maxSalary);

    JobInfo getJobById(Integer jobId);

    List<Map<String, Object>> filterAndSortJobInfo(List<Map<String, Object>> matchedScores);
} 