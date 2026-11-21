package com.example.photo_system.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.example.photo_system.entity.Photo;

public  interface PhotoService {

    Photo uploadPhoto(MultipartFile file, Long albumId, String photoDesc);

    void addPhoto(Photo photo);

 
    List<Photo> selectByAlbumId(Long albumId);

    List<Photo> searchByPhotoName(Long albumId, String keyword);

    Photo selectByPhotoId(Long photoId);

    int countByAlbumId(Long albumId);

    long sumSizeByAlbumId(Long albumId);

    int countByExtension(Long albumId, String extension);

    void softDeletePhoto(Long photoId);

    void softDeletePhotoBatch(List<Photo> photoList);

    List<Photo> selectDeletedPhotos(Long albumId);

    int numberInRecycled(Long albumId);

    void restorePhoto(Long photoId);

    void restorePhotos(List<Long> ids);

    void restoreAllByAlbumId(Long albumId);

    void physicallyDeletePhoto(Long photoId);

    void physicallyDeletePhotos(List<Long> ids);
    
    void clearRecycleBin(Long albumId);
}
