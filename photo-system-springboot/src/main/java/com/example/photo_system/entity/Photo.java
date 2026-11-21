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
@TableName("photo")
public class Photo {
    @TableId (value = "photo_id",type = IdType.AUTO)
    private Long photoId;
    @TableField ("album_id")
    private Long albumId;
    @TableField ("photo_name")
    private String photoName;
    @TableField ("photo_url")
    private String photoUrl;
    @TableField ("photo_desc")
    private String photoDesc;
    @TableField ("upload_time")
    private LocalDateTime uploadTime;
    @TableField ("photo_size_byte")
    private Long photoSizeByte;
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
