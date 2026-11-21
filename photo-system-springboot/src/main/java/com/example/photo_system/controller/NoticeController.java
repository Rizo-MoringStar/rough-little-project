package com.example.photo_system.controller;

import java.util.List;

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
import com.example.photo_system.entity.Notice;
import com.example.photo_system.service.NoticeService;
import com.github.pagehelper.PageInfo;

import jakarta.annotation.Resource;

@RestController 
@RequestMapping("/notice")
public class NoticeController {
    @Resource 
    NoticeService noticeService;

    @PostMapping("/add")
    public Result add(@RequestBody Notice notice){
        noticeService.add(notice);
        return Result.success();
    }

    @PutMapping("/update")
    public Result update(@RequestBody Notice notice){
        noticeService.update(notice);
        return Result.success();
    }
    
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Long id){
        noticeService.deleteById(id);
        return Result.success();
    }

    @DeleteMapping("/deleteBatch")
    public Result deleteBatch(@RequestBody List<Notice>list){
        noticeService.deleteBatch(list);
        return Result.success();
    }

    @GetMapping("selectAll")
    public Result selectPage(Notice notice){
        List<Notice>noticeList=noticeService.selectAll(notice);
        return Result.success(noticeList);
    }

    @GetMapping("/selectPage")
    public Result selectByTitlePage(@RequestParam (defaultValue = "1") Integer pageNum,
                                    @RequestParam (defaultValue = "10" )Integer pageSize,
                                    @RequestParam(required = false) String title){
        PageInfo<Notice> pageInfo=noticeService.selectNoticeByTitlePage(pageNum, pageSize, title);
        return Result.success(pageInfo);                        
    }

    
} 