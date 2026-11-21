package com.example.photo_system.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.example.photo_system.entity.Video;

public interface VideoService {
    Video uploadVideo(MultipartFile file, Long albumId, String videoDesc);

    void addVideo(Video video);

    List<Video> selectAllVideo(Long albumId);

    List<Video> searchByVideoName(Long albumId, String videoName);

    Video selectByVideoId(Long videoId);

    int countVideoByAlbumId(Long albumId);

    long sumVideoSizeByAlbumId(Long albumId);

    void softDeleteVideo(Long videoId);

    void softDeleteVideoBatch(List<Video> videoList);

    List<Video> selectDeletedVideos(Long albumId);

    int numberInRecycled(Long albumId);

    void restoreVideo(Long videoId);

    void restoreVideos(List<Long> ids);

    void restoreAllByAlbumId(Long albumId);

    void physicallyDeleteVideo(Long videoId);

    void physicallyDeleteVideos(List<Long> ids);

    void clearRecycleBin(Long albumId);
    
}
