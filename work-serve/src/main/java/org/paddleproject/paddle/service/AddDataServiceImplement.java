package org.paddleproject.paddle.service;

import org.paddleproject.paddle.entity.RecruitmentInformation;
import org.paddleproject.paddle.mapper.RecruitmentInformationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AddDataServiceImplement implements AddDataService{
    @Autowired
    RecruitmentInformationMapper RiMapper;
    @Override
    public void addData(List<RecruitmentInformation> Ri){
        RiMapper.insertInformation(Ri);
    }
}
