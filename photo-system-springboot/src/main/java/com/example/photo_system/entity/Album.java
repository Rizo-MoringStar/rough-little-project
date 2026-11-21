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
@TableName("album")
public class Album {
    @TableId (value = "album_id",type = IdType.AUTO)
    private Long albumId;
    @TableField ("user_id")
    private Long userId;
    @TableField ("album_name")
    private String albumName;
    @TableField ("create_time")
    private LocalDateTime createTime;
    @TableField ("album_desc")
    private String albumDesc;
    @TableField ("upload_time")
    private LocalDateTime uploadTime;
    @TableField ("album_size_byte")
    private Long albumSizeByte;
    @TableField ("storage")
    private String storage;
    @TableField ("delete_at")
    private LocalDateTime deleteAt;
}
