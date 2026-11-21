package com.example.photo_system.service;

import java.util.List;

import com.example.photo_system.entity.Album;

public interface AlbumService {
    
    void addAlbum(Album album);

    List<Album> selectAllAlbum();

    void softDeleteAlbum(Long albumId);

    void softDeleteAlbumBatch(List<Album> albumList);

    void updateAlbumName(Long albumId, String albumName);

    void updateAlbumDesc(Long albumId, String albumDesc);

    List<Album> selectByFuzzyAlbumname(Long userId, String albumName);

    Album selectByAlbumId(Long albumId);

    Long countAlbum(Long userId);

    Long sumAllAlbumByte(Long userId);

    List<Album> selectDeletedAlbum(Long userId);

    int numberInRecycled(Long userId);

    void restoreAlbum(Long albumId);

    void physicallyDeleteAlbum(Long albumId);
}
