package org.paddleproject.paddle.entity;

import lombok.Data;

@Data
public class TaggedInformation {
    private int id;
    private int qualification;
    private int salary;
    private int location;
    private int businessNature;
    private int field;
    private int workExperience;
    private int actual_salary;
    private int sixNum;
    private int fiveNum;

    /*.....*/


    public TaggedInformation(int id, int qualification, int salary, int location, int businessNature, int field, int workExperience, int actual_salary, int sixNum, int fiveNum) {
        this.id = id;
        this.qualification = qualification;
        this.salary = salary;
        this.location = location;
        this.businessNature = businessNature;
        this.field = field;
        this.workExperience = workExperience;
        this.actual_salary = actual_salary;
        this.sixNum = sixNum;
        this.fiveNum = fiveNum;
    }
}
