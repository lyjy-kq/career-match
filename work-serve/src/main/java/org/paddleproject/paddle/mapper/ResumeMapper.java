package org.paddleproject.paddle.mapper;

import org.apache.ibatis.annotations.*;
import org.paddleproject.paddle.entity.Resume;
import org.paddleproject.paddle.entity.JobInfo;

import java.util.List;

@Mapper
public interface ResumeMapper {
    
    @Select("SELECT * FROM resume WHERE userId = #{userId}")
    Resume getResumeByUserId(Integer userId);
    
    @Insert("INSERT INTO resume (userId, name, gender, phone, email, age, city, education, school, major, " +
            "workExperience, skills, projectExperience, selfDescription, jobIntention, " +
            "expectedSalary, certifications, languages, preferredLocation, socialLinks, hobbies, " +
            "graduationYear, availability, avatar, createTime) " +
            "VALUES (#{userId}, #{name}, #{gender}, #{phone}, #{email}, #{age}, #{city}, #{education}, #{school}, " +
            "#{major}, #{workExperience}, #{skills}, #{projectExperience}, #{selfDescription}, #{jobIntention}, " +
            "#{expectedSalary}, #{certifications}, #{languages}, #{preferredLocation}, #{socialLinks}, #{hobbies}, " +
            "#{graduationYear}, #{availability}, #{avatar}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "resumeId")
    int insertResume(Resume resume);
    
    @Update("UPDATE resume SET name = #{name}, gender = #{gender}, phone = #{phone}, email = #{email}, " +
            "age = #{age}, city = #{city}, education = #{education}, school = #{school}, major = #{major}, workExperience = #{workExperience}, " +
            "skills = #{skills}, projectExperience = #{projectExperience}, selfDescription = #{selfDescription}, " +
            "jobIntention = #{jobIntention}, expectedSalary = #{expectedSalary}, certifications = #{certifications}, " +
            "languages = #{languages}, preferredLocation = #{preferredLocation}, socialLinks = #{socialLinks}, " +
            "hobbies = #{hobbies}, graduationYear = #{graduationYear}, availability = #{availability}, avatar = #{avatar}, " +
            "updateTime = NOW() WHERE userId = #{userId}")
    int updateResume(Resume resume);
    
    @Delete("DELETE FROM resume WHERE userId = #{userId}")
    int deleteResumeByUserId(Integer userId);
    
    @Update("UPDATE resume SET avatar = #{avatar}, updateTime = NOW() WHERE userId = #{userId}")
    int updateAvatar(@Param("userId") Integer userId, @Param("avatar") String avatar);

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
        "<if test='minSalary != null'>",
        "AND leastSalary &gt;= #{minSalary}",
        "</if>",
        "<if test='maxSalary != null'>",
        "AND highestSalary &lt;= #{maxSalary}",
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
        "<if test='minSalary != null'>",
        "AND leastSalary &gt;= #{minSalary}",
        "</if>",
        "<if test='maxSalary != null'>",
        "AND highestSalary &lt;= #{maxSalary}",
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
} 