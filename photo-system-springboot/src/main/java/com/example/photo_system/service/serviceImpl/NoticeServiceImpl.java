package com.example.photo_system.service.serviceImpl;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.photo_system.entity.Notice;
import com.example.photo_system.entity.User;
import com.example.photo_system.exception.CustomerException;
import com.example.photo_system.mapper.NoticeMapper;
import com.example.photo_system.service.NoticeService;
import com.example.photo_system.utils.TokenUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;

import jakarta.annotation.Resource;

@Service
public class NoticeServiceImpl implements  NoticeService{
    
    
    @Resource 
    NoticeMapper noticeMapper;

    public  void add(Notice notice){
        User currentUser = TokenUtils.getCurrentUser();
        if (currentUser == null) {
            throw new CustomerException("401", "未登录");
        }
        if ("GUEST".equalsIgnoreCase(currentUser.getRole())) {
            throw new CustomerException("403", "您不具备权限");
        }
        notice.setCreateTime(LocalDateTime.now());
        noticeMapper.addNotice(notice);
    }

    public void update(Notice notice){
        noticeMapper.updateNotice(notice);
    }

    public void deleteById(Long noticeId){                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                         
        noticeMapper.deleteById(noticeId);
    }

    public void deleteBatch(List<Notice> list){
        for(Notice notice:list){
            this.deleteById(notice.getNoticeId());
        }
    }

    public Notice SelectById(Long noticeId){
        return noticeMapper.selectByNoticeId(noticeId);
    }

    public List<Notice> selectAll(Notice notice){
        return noticeMapper.selectAll();
    }

    public PageInfo<Notice> selectNoticeByTitlePage(Integer pageNum, Integer pageSize, String title) {
        PageHelper.startPage(pageNum, pageSize);
        List<Notice> list;
        if (title != null && !title.isEmpty()) {
            list = noticeMapper.selectByTitle(title);
        } else {
            list = noticeMapper.selectAll();
        }
        return PageInfo.of(list);
    }
}
