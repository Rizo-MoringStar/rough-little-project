package com.example.photo_system.controller;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.photo_system.common.Result;
import com.example.photo_system.entity.Introduction;
import com.example.photo_system.service.IntroductionService;
import com.github.pagehelper.PageInfo;

import jakarta.annotation.Resource;


@RestController 
@RequestMapping("/introduction")
public class IntroductionController {
    @Resource 
    IntroductionService introductionService;

    @PostMapping("/add")
    public Result add(@RequestBody Introduction introduction){
        introductionService.add(introduction);
        return Result.success();
    }

    @PutMapping("/update")
    public Result update(@RequestBody Introduction introduction){
        introductionService.update(introduction);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Long id){
        introductionService.deleteById(id);
        return Result.success();
    }

    @GetMapping("/selectPage")
    public Result selectPage(@RequestParam(defaultValue="1")Integer pageNum,
                             @RequestParam(defaultValue="10")Integer pageSize,
                             @RequestParam(required = false) String title){
        PageInfo<Introduction> pageInfo=introductionService.selectPage(pageNum, pageSize, title);
        return Result.success(pageInfo);
    }
}
