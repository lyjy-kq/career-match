package org.paddleproject.paddle.entity;

import lombok.Data;

@Data
public class RecruitmentInformation {
    String position;
    String company;
    String slavery;
    String location;
    String workExperience;
    String qualification;
    String businessNature;
    String scale;
    String detailPage;
    String recruitNumber;
    String jobDescription;
    String field;
    String valid;

    public RecruitmentInformation() {
    }

    public RecruitmentInformation(String position, String company, String slavery, String location, String workExperience, String qualification, String businessNature, String scale, String detailPage, String recruitNumber, String jobDescription, String field) {
        this.position = position;
        this.company = company;
        this.slavery = slavery;
        this.location = location;
        this.workExperience = workExperience;
        this.qualification = qualification;
        this.businessNature = businessNature;
        this.scale = scale;
        this.detailPage = detailPage;
        this.recruitNumber = recruitNumber;
        this.jobDescription = jobDescription;
        this.field = field;
        this.valid = String.valueOf(1);
    }

    public RecruitmentInformation(String company, String slavery, String location, String qualification, String businessNature, String detailPage, String jobDescription) {
        this.company = company;
        this.slavery = slavery;
        this.location = location;
        this.qualification = qualification;
        this.businessNature = businessNature;
        this.detailPage = detailPage;
        this.jobDescription = jobDescription;
    }
}
