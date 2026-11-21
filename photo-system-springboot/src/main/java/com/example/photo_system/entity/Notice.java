package com.example.photo_system.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;
import lombok.NoArgsConstructor;



@Data 
@NoArgsConstructor 
@TableName("notice")
public class Notice {
    @TableId (value = "notice_id",type = IdType.AUTO)
    private Long noticeId;
    @TableField ("title")
    private String title;
    @TableField ("content")
    private String content;
    @TableField ("create_time")
    private LocalDateTime createTime;
}
