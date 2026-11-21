package com.example.photo_system.service.serviceImpl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.photo_system.entity.Album;
import com.example.photo_system.entity.User;
import com.example.photo_system.exception.CustomerException;
import com.example.photo_system.mapper.AlbumMapper;
import com.example.photo_system.mapper.PhotoMapper;
import com.example.photo_system.mapper.VideoMapper;
import com.example.photo_system.service.AlbumService;
import com.example.photo_system.service.FileService;
import com.example.photo_system.utils.TokenUtils;

import jakarta.annotation.Resource;

@Service
public class AlbumServiceImpl implements AlbumService {

    @Resource
    AlbumMapper albumMapper;
    @Resource
    PhotoMapper photoMapper;
    @Resource
    VideoMapper videoMapper;
    @Resource
    FileService fileService;

    public void addAlbum(Album album) {
        User currentUser = TokenUtils.getCurrentUser();
        if (currentUser == null) {
            throw new CustomerException("401", "未登录");
        }
        Long userId = currentUser.getUserId();

        String storage = fileService.createAlbumDir(userId);

        album.setUserId(userId);
        album.setStorage(storage);
        album.setCreateTime(LocalDateTime.now());
        album.setUploadTime(LocalDateTime.now());
        album.setAlbumSizeByte(0L);

        albumMapper.addAlbum(album);
    }

    public List<Album> selectAllAlbum() {
        User currentUser = TokenUtils.getCurrentUser();
        Long userId = currentUser == null ? null : currentUser.getUserId();
        return albumMapper.selectByUserId(userId);
    }

    public void softDeleteAlbum(Long albumId) {
        Album album = albumMapper.selectByAlbumId(albumId);
        if (album == null) {
            throw new CustomerException("404", "相册不存在或已删除");
        }
        albumMapper.softDeleteById(albumId);
        // 联动软删照片、视频
        photoMapper.softDeleteAllByAlbumId(albumId);
        videoMapper.softDeleteAllByAlbumId(albumId);
    }

    public void softDeleteAlbumBatch(List<Album> albumList) {
        if (albumList == null) {
            return;
        }
        for (Album album : albumList) {
            this.softDeleteAlbum(album.getAlbumId());
        }
    }

    public void updateAlbumName(Long albumId, String albumName) {
        albumMapper.updateAlbumName(albumId, albumName);
    }

    public void updateAlbumDesc(Long albumId, String albumDesc) {
        albumMapper.updateAlbumDesc(albumId, albumDesc);
    }

    public List<Album> selectByFuzzyAlbumname(Long userId, String albumName) {
        return albumMapper.searchByAlbumName(userId, albumName);
    }

    public Album selectByAlbumId(Long albumId) {
        return albumMapper.selectByAlbumId(albumId);
    }

    public Long countAlbum(Long userId) {
        return albumMapper.countByUserId(userId);
    }

    public Long sumAllAlbumByte(Long userId) {
        return albumMapper.sumSizeByUserId(userId);
    }

    public List<Album> selectDeletedAlbum(Long userId) {
        return albumMapper.selectDeletedByUserId(userId);
    }

    public int numberInRecycled(Long userId) {
        return albumMapper.countDeletedByUserId(userId);
    }

    public void restoreAlbum(Long albumId) {
        Album album = albumMapper.selectDeletedById(albumId);
        if (album == null) {
            throw new CustomerException("404", "相册不存在或未在回收站");
        }
        albumMapper.restoreById(albumId);
        // 联动恢复照片、视频
        photoMapper.restoreAllByAlbumId(albumId);
        videoMapper.restoreAllVideoByAlbumId(albumId);
    }

    public void physicallyDeleteAlbum(Long albumId) {
        Album album = albumMapper.selectDeletedById(albumId);
        if (album == null) {
            throw new CustomerException("404", "相册不存在或未在回收站");
        }
        // 先删数据库（三张表）
        photoMapper.physicallyDeleteAllByAlbumId(albumId);
        videoMapper.physicallyDeleteAllVideoByAlbumId(albumId);
        albumMapper.physicallyDeleteById(albumId);
        // 再删磁盘目录（FileService 内部已兜底：失败只记日志，不抛异常）
        if (album.getStorage() != null && !album.getStorage().isBlank()) {
            fileService.deleteDirectory(album.getStorage());
        }
    }
}
