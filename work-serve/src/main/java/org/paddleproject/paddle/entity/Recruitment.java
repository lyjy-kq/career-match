package org.paddleproject.paddle.entity;

import lombok.Data;

@Data
public class Recruitment {
    private int id;
    private  String position;
    private  String company;
    private  String salary;
    private  String location;
    private  String qualification;
    private String experience;
    private String businessNature;
    private String detailPage;
    private String jobDescription;

    public Recruitment(int id, String position, String company, String salary, String location, String qualification, String experience, String businessNature, String detailPage, String jobDescription) {
        this.id = id;
        this.position = position;
        this.company = company;
        this.salary = salary;
        this.location = location;
        this.qualification = qualification;
        this.experience = experience;
        this.businessNature = businessNature;
        this.detailPage = detailPage;
        this.jobDescription = jobDescription;
    }
}
