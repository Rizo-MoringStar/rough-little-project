package com.example.photo_system.common;


import lombok.Data;

@Data
public class AlbumStats {
    /** 相册相对路径，如 user_1/album_xxx */
    private String albumStorage;
    /** 相册绝对路径 */
    private String albumPath;
    /** 相册目录总大小（含 photo + video） */
    private long albumSize;

    /** photo 子目录 */
    private String photoDir;
    private String photoPath;
    private long photoSize;
    private int photoCount;

    /** video 子目录 */
    private String videoDir;
    private String videoPath;
    private long videoSize;
    private int videoCount;
}
