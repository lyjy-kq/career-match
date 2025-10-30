package org.paddleproject.paddle.mapper;

import org.apache.ibatis.annotations.*;
import org.paddleproject.paddle.entity.JobInfo;
import java.util.List;

@Mapper
public interface JobMapper {
    @Select({
        "<script>",
        "SELECT * FROM job_full_infomation",
        "WHERE 1=1",
        "<if test='job != null and job != \"\"'>",
        "AND job LIKE CONCAT('%', #{job}, '%')",
        "</if>",
        "<if test='company != null and company != \"\"'>",
        "AND company LIKE CONCAT('%', #{company}, '%')",
        "</if>",
        "<if test='desc != null and desc != \"\"'>",
        "AND `desc` LIKE CONCAT('%', #{desc}, '%')",
        "</if>",
        "<if test='city != null and city != \"\"'>",
        "AND position LIKE CONCAT('%', #{city}, '%')",
        "</if>",
        "<if test='degree != null and degree != \"\"'>",
        "AND degree = #{degree}",
        "</if>",
        "<if test='experience != null and experience != 0'>",
        "AND experience = #{experience}",
        "</if>",
        "<if test='minSalary != null and maxSalary != null'>",
        "AND leastSalary &lt;= #{maxSalary} AND highestSalary &gt;= #{minSalary}",
        "</if>",
        "LIMIT #{limit} OFFSET #{offset}",
        "</script>"
    })
    List<JobInfo> getJobList(
        @Param("job") String job,
        @Param("company") String company,
        @Param("desc") String desc,
        @Param("city") String city,
        @Param("degree") String degree,
        @Param("experience") Integer experience,
        @Param("minSalary") Integer minSalary,
        @Param("maxSalary") Integer maxSalary,
        @Param("limit") int limit,
        @Param("offset") int offset
    );

    @Select({
        "<script>",
        "SELECT COUNT(*) FROM job_full_infomation",
        "WHERE 1=1",
        "<if test='job != null and job != \"\"'>",
        "AND job LIKE CONCAT('%', #{job}, '%')",
        "</if>",
        "<if test='company != null and company != \"\"'>",
        "AND company LIKE CONCAT('%', #{company}, '%')",
        "</if>",
        "<if test='desc != null and desc != \"\"'>",
        "AND `desc` LIKE CONCAT('%', #{desc}, '%')",
        "</if>",
        "<if test='city != null and city != \"\"'>",
        "AND position LIKE CONCAT('%', #{city}, '%')",
        "</if>",
        "<if test='degree != null and degree != \"\"'>",
        "AND degree = #{degree}",
        "</if>",
        "<if test='experience != null and experience != 0'>",
        "AND experience = #{experience}",
        "</if>",
        "<if test='minSalary != null and maxSalary != null'>",
        "AND leastSalary &lt;= #{maxSalary} AND highestSalary &gt;= #{minSalary}",
        "</if>",
        "</script>"
    })
    int getJobCount(
        @Param("job") String job,
        @Param("company") String company,
        @Param("desc") String desc,
        @Param("city") String city,
        @Param("degree") String degree,
        @Param("experience") Integer experience,
        @Param("minSalary") Integer minSalary,
        @Param("maxSalary") Integer maxSalary
    );

    @Insert("INSERT INTO job_full_infomation (address, job, company, isFullName, position, longitude, latitude, `desc`, degree, experience, skill, warefare, leastSalary, highestSalary, firstScanDate, recordUpdateDate) " +
            "VALUES (#{address}, #{job}, #{company}, #{isFullName}, #{position}, #{longitude}, #{latitude}, #{desc}, #{degree}, #{experience}, #{skill}, #{warefare}, #{leastSalary}, #{highestSalary}, #{firstScanDate}, #{recordUpdateDate})")
    int addJob(JobInfo jobInfo);

    @Delete("TRUNCATE TABLE job_full_infomation")
    void deleteAllJobs();
} 