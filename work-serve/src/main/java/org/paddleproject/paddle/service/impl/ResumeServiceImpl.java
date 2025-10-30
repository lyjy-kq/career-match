package org.paddleproject.paddle.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.paddleproject.paddle.entity.Resume;
import org.paddleproject.paddle.entity.JobInfo;
import org.paddleproject.paddle.mapper.ResumeMapper;
import org.paddleproject.paddle.service.ResumeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class ResumeServiceImpl implements ResumeService {

    @Autowired
    private ResumeMapper resumeMapper;
    
    @Autowired(required = false)
    private JdbcTemplate jdbcTemplate;
    
    @Override
    public Resume getResumeByUserId(Integer userId) {
        try {
            log.info("获取用户ID为{}的简历信息", userId);
            return resumeMapper.getResumeByUserId(userId);
        } catch (Exception e) {
            log.error("获取简历信息失败", e);
            return null;
        }
    }
    
    @Override
    public boolean createResume(Resume resume) {
        try {
            log.info("创建用户ID为{}的简历信息", resume.getUserId());
            return resumeMapper.insertResume(resume) > 0;
        } catch (Exception e) {
            log.error("创建简历失败", e);
            return false;
        }
    }
    
    @Override
    public boolean updateResume(Resume resume) {
        try {
            log.info("更新用户ID为{}的简历信息", resume.getUserId());
            return resumeMapper.updateResume(resume) > 0;
        } catch (Exception e) {
            log.error("更新简历失败", e);
            return false;
        }
    }
    
    @Override
    public boolean deleteResume(Integer userId) {
        try {
            log.info("删除用户ID为{}的简历信息", userId);
            return resumeMapper.deleteResumeByUserId(userId) > 0;
        } catch (Exception e) {
            log.error("删除简历失败", e);
            return false;
        }
    }

    @Override
    public boolean updateAvatar(Integer userId, String avatar) {
        try {
            log.info("更新用户ID为{}的简历头像", userId);
            return resumeMapper.updateAvatar(userId, avatar) > 0;
        } catch (Exception e) {
            log.error("更新简历头像失败", e);
            return false;
        }
    }

    @Override
    public List<JobInfo> getJobList(String job, String company, String desc, String city, String degree, Integer experience, Integer minSalary, Integer maxSalary, int limit, int offset) {
        return resumeMapper.getJobList(job, company, desc, city, degree, experience, minSalary, maxSalary, limit, offset);
    }

    @Override
    public int getJobCount(String job, String company, String desc, String city, String degree, Integer experience, Integer minSalary, Integer maxSalary) {
        return resumeMapper.getJobCount(job, company, desc, city, degree, experience, minSalary, maxSalary);
    }

    @Override
    public JobInfo getJobById(Integer jobId) {
        if (jdbcTemplate == null) {
            return null; // Or handle this case appropriately
        }
        try {
            String sql = "SELECT id, address, job, company, position, " +
                         "longitude, latitude, `desc`, degree, experience, skill, warefare, " +
                         "leastSalary, highestSalary, firstScanDate, recordUpdateDate " +
                         "FROM job_full_infomation WHERE id = ?";
            return jdbcTemplate.queryForObject(sql, new BeanPropertyRowMapper<>(JobInfo.class), jobId);
        } catch (Exception e) {
            log.error("根据ID获取岗位信息失败, jobId: {}", jobId, e);
            return null;
        }
    }

    @Override
    public List<Map<String, Object>> filterAndSortJobInfo(List<Map<String, Object>> matchedScores) {
        if (matchedScores == null || matchedScores.isEmpty()) {
            return new java.util.ArrayList<>();
        }

        List<Integer> jobIds = matchedScores.stream()
                .map(score -> {
                    Object idObj = score.get("job_id");
                    // 增加健壮性，确保对象是数字类型
                    if (idObj instanceof Number) {
                        return ((Number) idObj).intValue();
                    }
                    return null;
                })
                .filter(java.util.Objects::nonNull) // 过滤掉所有非法的null条目
                .collect(java.util.stream.Collectors.toList());

        // 关键修复：如果过滤后没有有效的ID，则直接返回空列表，避免生成无效SQL
        if (jobIds.isEmpty()) {
            log.warn("在对匹配结果进行数据库验证时，未发现任何有效的 job_id。");
            return new java.util.ArrayList<>();
        }

        // 构建 SQL 查询以验证 ID 是否存在
        String sql = "SELECT id FROM job_full_infomation WHERE id IN (" +
                jobIds.stream().map(String::valueOf).collect(java.util.stream.Collectors.joining(",")) +
                ")";

        List<Integer> existingIds = jdbcTemplate.queryForList(sql, Integer.class);
        java.util.Set<Integer> existingIdsSet = new java.util.HashSet<>(existingIds);

        // 过滤并保留原始顺序
        return matchedScores.stream()
                .filter(score -> {
                    Object idObj = score.get("job_id");
                    if (idObj instanceof Number) {
                        return existingIdsSet.contains(((Number) idObj).intValue());
                    }
                    return false;
                })
                .collect(java.util.stream.Collectors.toList());
    }
} 