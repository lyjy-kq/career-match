package org.paddleproject.paddle.entity;

import lombok.Data;

/**
 * 职位信息实体，对应job_full_infomation表
 */
@Data
public class JobFullInformation {
    /** 主键ID */
    private Integer id;
    /** 工作地点 */
    private String address;
    /** 职位名称 */
    private String job;
    /** 公司名称 */
    private String company;
    /** 岗位名称 */
    private String position;
    /** 学历要求 */
    private String degree;
    /** 经验要求 */
    private String experience;
    /** 技能要求 */
    private String skill;
    /** 最低薪资 */
    private Double leastSalary;
    /** 最高薪资 */
    private Double highestSalary;
} 