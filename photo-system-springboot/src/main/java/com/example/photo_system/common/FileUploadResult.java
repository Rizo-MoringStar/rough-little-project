package com.example.photo_system.common;


import java.time.LocalDateTime;

import lombok.Data;

@Data
public class FileUploadResult {
    /** 相对路径，直接写入 Photo.storage / Video.storage */
    private String storage;
    /** 落盘后的文件名（时间戳_uuid_原名） */
    private String fileName;
    /** 用户上传时的原始文件名 */
    private String originalName;
    /** 扩展名，带点，如 ".jpg"、".mp4" */
    private String extension;
    /** MIME 类型，如 "image/jpeg" */
    private String mimeType;
    /** 文件大小（字节） */
    private long size;
    /** 图片宽（视频暂为 0） */
    private int width;
    /** 图片高（视频暂为 0） */
    private int height;
    /** 访问 URL，如 /files/download/user_1/album_xxx/photo/xxx.jpg */
    private String url;
    private LocalDateTime uploadTime;
}