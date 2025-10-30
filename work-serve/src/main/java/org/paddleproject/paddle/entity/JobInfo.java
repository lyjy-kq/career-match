package org.paddleproject.paddle.entity;

import lombok.Data;

@Data
public class JobInfo {
    private Integer id;
    private String address;
    private String job;
    private String company;
    private Boolean isFullName;
    private String position;
    private Double longitude;
    private Double latitude;
    private String desc;
    private String degree;
    private Integer experience;
    private String skill;
    private String warefare;
    private Integer leastSalary;
    private Integer highestSalary;
    private String firstScanDate;
    private String recordUpdateDate;
} 