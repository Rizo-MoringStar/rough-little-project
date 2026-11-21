package com.example.photo_system.service.serviceImpl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.photo_system.entity.Introduction;
import com.example.photo_system.mapper.IntroductionMapper;
import com.example.photo_system.service.IntroductionService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;

import jakarta.annotation.Resource;

@Service
public class IntroductionServiceImpl implements IntroductionService {
    
    @Resource 
    IntroductionMapper introductionMapper;

    public void add(Introduction introduction){
        introduction.setCreateTime(LocalDateTime.now());
        introductionMapper.addIntroduction(introduction);
    }

    public void update(Introduction introduction){
        introduction.setCreateTime(LocalDateTime.now());
        introductionMapper.updateIntroduction(introduction);
    }

    public void deleteById(Long introductionId){
        introductionMapper.deleteIntroduction(introductionId);
    }

    public List<Introduction> selectAll(Introduction introduction){
        return introductionMapper.getAllIntroduction();
    }

    public PageInfo<Introduction> selectPage(Integer pageNum,Integer pageSize,String title){
        PageHelper.startPage(pageNum,pageSize);
        List<Introduction>list;
        if(title!=null&&!title.isEmpty()){
            list=introductionMapper.selectByTitle(title);
        }else{
            list=introductionMapper.getAllIntroduction();
        }
        return PageInfo.of(list);
    }
}
