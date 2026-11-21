package com.example.photo_system.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.photo_system.common.Result;
import com.example.photo_system.entity.Photo;
import com.example.photo_system.exception.CustomerException;
import com.example.photo_system.service.PhotoService;

import jakarta.annotation.Resource;


@RestController
@RequestMapping("/photo")
public class PhotoController {

    @Resource
    PhotoService photoService;


    @PostMapping("/upload")
    public Result upload(@RequestParam("file") MultipartFile file,
                         @RequestParam Long albumId,
                         @RequestParam(required = false) String photoDesc) {
        if (file == null || file.isEmpty()) {
            throw new CustomerException("400", "上传照片不能为空");
        }
        Photo photo = photoService.uploadPhoto(file, albumId, photoDesc);
        return Result.success(photo);
    }

    
    @GetMapping("/list")
    public Result list(@RequestParam Long albumId) {
        return Result.success(photoService.selectByAlbumId(albumId));
    }

    
    @GetMapping("/search")
    public Result search(@RequestParam Long albumId,
                         @RequestParam String keyword) {
        return Result.success(photoService.searchByPhotoName(albumId, keyword));
    }

    
    @GetMapping("/{photoId}")
    public Result detail(@PathVariable Long photoId) {
        return Result.success(photoService.selectByPhotoId(photoId));
    }

   
    @GetMapping("/count")
    public Result count(@RequestParam Long albumId) {
        return Result.success(photoService.countByAlbumId(albumId));
    }

  
    @GetMapping("/sum-size")
    public Result sumSize(@RequestParam Long albumId) {
        return Result.success(photoService.sumSizeByAlbumId(albumId));
    }


    @GetMapping("/count-extension")
    public Result countExtension(@RequestParam Long albumId,
                                 @RequestParam String extension) {
        return Result.success(photoService.countByExtension(albumId, extension));
    }

    
    @DeleteMapping("/{photoId}")
    public Result delete(@PathVariable Long photoId) {
        photoService.softDeletePhoto(photoId);
        return Result.success();
    }

    
    @DeleteMapping("/batch")
    public Result deleteBatch(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.success();
        }
        List<Photo> photoList = new ArrayList<>();
        for (Long id : ids) {
            Photo p = new Photo();
            p.setPhotoId(id);
            photoList.add(p);
        }
        photoService.softDeletePhotoBatch(photoList);
        return Result.success();
    }

    
    @GetMapping("/recycle")
    public Result recycleList(@RequestParam Long albumId) {
        return Result.success(photoService.selectDeletedPhotos(albumId));
    }

    
    @GetMapping("/recycle/count")
    public Result recycleCount(@RequestParam Long albumId) {
        return Result.success(photoService.numberInRecycled(albumId));
    }

    
    @PutMapping("/restore/{photoId}")
    public Result restore(@PathVariable Long photoId) {
        photoService.restorePhoto(photoId);
        return Result.success();
    }

  
    @PutMapping("/restore/batch")
    public Result restoreBatch(@RequestBody List<Long> ids) {
        photoService.restorePhotos(ids);
        return Result.success();
    }

    @PutMapping("/restore/all")
    public Result restoreAll(@RequestParam Long albumId) {
        photoService.restoreAllByAlbumId(albumId);
        return Result.success();
    }

  
    @DeleteMapping("/permanent/{photoId}")
    public Result permanentDelete(@PathVariable Long photoId) {
        photoService.physicallyDeletePhoto(photoId);
        return Result.success();
    }

    @DeleteMapping("/permanent/batch")
    public Result permanentDeleteBatch(@RequestBody List<Long> ids) {
        photoService.physicallyDeletePhotos(ids);
        return Result.success();
    }

    @DeleteMapping("/recycle/clear")
    public Result clearRecycleBin(@RequestParam Long albumId) {
        photoService.clearRecycleBin(albumId);
        return Result.success();
    }
}