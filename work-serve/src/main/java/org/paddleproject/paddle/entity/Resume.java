package org.paddleproject.paddle.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Resume {
    private Integer resumeId;
    private Integer userId;
    private String name;
    private String gender;
    private String phone;
    private String email;
    private Integer age;
    private String education;
    private String school;
    private String major;
    private String workExperience;
    private String skills;
    private String projectExperience;
    private String selfDescription;
    private String jobIntention;
    private String expectedSalary;
    private String certifications;
    private String languages;
    private String preferredLocation;
    private String socialLinks;
    private String hobbies;
    private String graduationYear;
    private String availability;
    private String avatar;
    private String city;
    private Date createTime;
    private Date updateTime;
} 