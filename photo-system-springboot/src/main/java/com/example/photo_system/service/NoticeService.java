package com.example.photo_system.service;

import java.util.List;

import com.example.photo_system.entity.Notice;
import com.github.pagehelper.PageInfo;

public interface NoticeService {

    public  void add(Notice notice);

    public void update(Notice notice);

    public void deleteById(Long noticeId);

    public void deleteBatch(List<Notice> list);

    public Notice SelectById(Long noticeId);

    public List<Notice> selectAll(Notice notice);

    public PageInfo<Notice> selectNoticeByTitlePage(Integer pageNum, Integer pageSize, String title);

}
