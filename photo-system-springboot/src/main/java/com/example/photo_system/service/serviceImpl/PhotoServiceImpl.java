package com.example.photo_system.service.serviceImpl;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.photo_system.common.FileUploadResult;
import com.example.photo_system.entity.Album;
import com.example.photo_system.entity.Photo;
import com.example.photo_system.entity.User;
import com.example.photo_system.exception.CustomerException;
import com.example.photo_system.mapper.AlbumMapper;
import com.example.photo_system.mapper.PhotoMapper;
import com.example.photo_system.service.FileService;
import com.example.photo_system.service.PhotoService;
import com.example.photo_system.utils.TokenUtils;

import jakarta.annotation.Resource;

@Service
public class PhotoServiceImpl implements PhotoService{
    @Resource
    PhotoMapper photoMapper;
    @Resource
    AlbumMapper albumMapper;
    @Resource
    FileService fileService;

    /**
     * 新增照片
     * 说明：文件本身由 Controller/FileService 先落盘，并把 storage/photoUrl 塞进 Photo，
     *      这里只做业务校验 + 补字段 + 入库。
     */
    public void addPhoto(Photo photo) {
        User currentUser = TokenUtils.getCurrentUser();
        if (currentUser == null) {
            throw new CustomerException("401", "未登录");
        }

        // 校验相册存在（且未被软删）
        Album album = albumMapper.selectByAlbumId(photo.getAlbumId());
        if (album == null) {
            throw new CustomerException("404", "相册不存在或已删除");
        }

        // 补全默认字段
        if (photo.getUploadTime() == null) {
            photo.setUploadTime(LocalDateTime.now());
        }
        if (photo.getPhotoSizeByte() == null) {
            photo.setPhotoSizeByte(0L);
        }

        photoMapper.addPhoto(photo);
    }

    public Photo uploadPhoto(MultipartFile file, Long albumId, String photoDesc) {
        User currentUser = TokenUtils.getCurrentUser();
        if (currentUser == null) {
            throw new CustomerException("401", "未登录");
        }
        if (file == null || file.isEmpty()) {
            throw new CustomerException("400", "上传照片不能为空");
        }
        Album album = albumMapper.selectByAlbumId(albumId);
        if (album == null) {
            throw new CustomerException("404", "相册不存在或已删除");
        }
        if (album.getStorage() == null || album.getStorage().isBlank()) {
            throw new CustomerException("500", "相册存储路径为空");
        }

        FileUploadResult r = fileService.uploadPhoto(file, album.getStorage());

        Photo photo = new Photo();
        photo.setAlbumId(albumId);
        photo.setPhotoName(r.getOriginalName());
        photo.setPhotoUrl(r.getUrl());
        photo.setPhotoDesc(photoDesc);
        photo.setUploadTime(r.getUploadTime());
        photo.setPhotoSizeByte(r.getSize());
        photo.setWidth(r.getWidth());
        photo.setHeight(r.getHeight());
        photo.setStorage(r.getStorage());
        photo.setExtension(r.getExtension());
        photoMapper.addPhoto(photo);
        return photo;
    }

    public List<Photo> selectByAlbumId(Long albumId) {
        return photoMapper.selectByAlbumId(albumId);
    }

    public List<Photo> searchByPhotoName(Long albumId, String keyword) {
        return photoMapper.searchByPhotoName(albumId, keyword);
    }

    public Photo selectByPhotoId(Long photoId) {
        return photoMapper.selectActiveById(photoId);
    }

    public int countByAlbumId(Long albumId) {
        return photoMapper.countByAlbumId(albumId);
    }

    public long sumSizeByAlbumId(Long albumId) {
        return photoMapper.sumSizeByAlbumId(albumId);
    }

    public int countByExtension(Long albumId, String extension) {
        return photoMapper.countByExtension(albumId, extension);
    }

    // ------------------------------------------------------------------
    // 软删除（进回收站）
    // ------------------------------------------------------------------

    public void softDeletePhoto(Long photoId) {
        // 校验存在
        Photo photo = photoMapper.selectActiveById(photoId);
        if (photo == null) {
            throw new CustomerException("404", "照片不存在或已删除");
        }
        photoMapper.softDeletePhotoById(photoId);
    }

    public void softDeletePhotoBatch(List<Photo> photoList) {
        if (photoList == null || photoList.isEmpty()) {
            return;
        }
        for (Photo photo : photoList) {
            this.softDeletePhoto(photo.getPhotoId());
        }
    }

    // ------------------------------------------------------------------
    // 回收站查询
    // ------------------------------------------------------------------

    public List<Photo> selectDeletedPhotos(Long albumId) {
        return photoMapper.selectDeletedByAlbumId(albumId);
    }

    public int numberInRecycled(Long albumId) {
        return photoMapper.countDeletedByAlbumId(albumId);
    }

    // ------------------------------------------------------------------
    // 恢复
    // ------------------------------------------------------------------

    public void restorePhoto(Long photoId) {
        // 校验该照片确实在回收站
        Photo photo = photoMapper.selectDeletedById(photoId);
        if (photo == null) {
            throw new CustomerException("404", "照片不存在或未在回收站");
        }
        // 防止"孤儿数据"：所属相册若也已被软删，需先恢复相册
        if (albumMapper.selectByAlbumId(photo.getAlbumId()) == null) {
            throw new CustomerException("400", "所属相册已删除，请先恢复相册");
        }
        photoMapper.restoreById(photoId);
    }

    public void restorePhotos(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        for (Long id : ids) {
            this.restorePhoto(id);
        }
    }

    public void restoreAllByAlbumId(Long albumId) {
        // 相册必须存在
        if (albumMapper.selectByAlbumId(albumId) == null) {
            throw new CustomerException("404", "相册不存在或已删除");
        }
        photoMapper.restoreAllByAlbumId(albumId);
    }

    // ------------------------------------------------------------------
    // 物理删除（彻底删除）
    // ------------------------------------------------------------------

    public void physicallyDeletePhoto(Long photoId) {
        // 只删已软删除的，防止误删正常数据
        Photo photo = photoMapper.selectDeletedById(photoId);
        if (photo == null) {
            throw new CustomerException("404", "照片不存在或未在回收站");
        }

        // 先删数据库
        photoMapper.physicallyDeleteById(photoId);

        // 再删磁盘文件（FileService 内部已兜底：不存在/失败只记日志，不抛异常）
        if (photo.getStorage() != null && !photo.getStorage().isBlank()) {
            fileService.deleteFile(photo.getStorage());
        }
    }

    /**
     * 批量物理删除：逐条校验回收站状态 → 收集 storage →
     * 先批量删库 → 再批量删盘（用 FileService.deleteFiles 一次遍历，避免循环拼路径）
     */
    public void physicallyDeletePhotos(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }

        List<Long> validIds = new ArrayList<>();
        List<String> storages = new ArrayList<>();

        for (Long id : ids) {
            Photo photo = photoMapper.selectDeletedById(id);
            // 跳过不在回收站的 id（防止误删正常数据），也可按业务需求改为抛异常
            if (photo == null) {
                continue;
            }
            validIds.add(id);
            if (photo.getStorage() != null && !photo.getStorage().isBlank()) {
                storages.add(photo.getStorage());
            }
        }

        if (validIds.isEmpty()) {
            return;
        }

        // 先删数据库（SQL 本身也带了 delete_at IS NOT NULL 双保险）
        photoMapper.physicallyDeleteByIds(validIds);

        // 再批量删磁盘文件
        fileService.deleteFiles(storages);
    }

    /**
     * 清空某相册回收站：先查出回收站照片收集 storage → 先清库 → 再批量删盘
     */
    public void clearRecycleBin(Long albumId) {
        List<Photo> deletedList = photoMapper.selectDeletedByAlbumId(albumId);

        List<String> storages = new ArrayList<>();
        if (deletedList != null) {
            for (Photo photo : deletedList) {
                if (photo.getStorage() != null && !photo.getStorage().isBlank()) {
                    storages.add(photo.getStorage());
                }
            }
        }

        // 先清数据库
        photoMapper.clearRecycleBin(albumId);

        // 再批量删磁盘文件
        fileService.deleteFiles(storages);
    }
}
