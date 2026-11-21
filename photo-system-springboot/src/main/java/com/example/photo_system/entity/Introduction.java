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
@TableName("introduction")
public class Introduction {
    @TableId (value = "introduction_id",type = IdType.AUTO)
    private Long introductionId;
    @TableField ("user_id")
    private Long userId;
    @TableField ("img")
    private String img;
    @TableField ("title")
    private String title;
    @TableField ("content")
    private String content;
    @TableField ("create_time")
    private LocalDateTime createTime;
}
