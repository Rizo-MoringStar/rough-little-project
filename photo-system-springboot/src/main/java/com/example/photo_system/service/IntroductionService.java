package com.example.photo_system.service;

import java.util.List;

import com.example.photo_system.entity.Introduction;
import com.github.pagehelper.PageInfo;

public interface IntroductionService {

    public void add(Introduction introduction);

    public void update(Introduction introduction);

    public void deleteById(Long introductionId);

    public List<Introduction> selectAll(Introduction introduction);

    public PageInfo<Introduction> selectPage(Integer pageNum,Integer pageSize,String title);
    
}
