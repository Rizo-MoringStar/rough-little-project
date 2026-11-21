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
@TableName("video")
public class Video {
    @TableId (value = "video_id",type = IdType.AUTO)
    private Long videoId;
    @TableField ("album_id")
    private Long albumId;
    @TableField ("video_name")
    private String videoName;
    @TableField ("video_url")
    private String videoUrl;
    @TableField ("video_desc")
    private String videoDesc;
    @TableField ("upload_time")
    private LocalDateTime uploadTime;
    @TableField ("video_size_byte")
    private Long videoSizeByte;
    @TableField ("width")
    private int width;
    @TableField ("height")
    private int height;
    @TableField ("delete_at")
    private LocalDateTime deleteAt;
    @TableField ("storage")
    private String storage;
    @TableField ("extension")
    private String extension;
}
