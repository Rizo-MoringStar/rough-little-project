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
import com.example.photo_system.entity.Video;
import com.example.photo_system.exception.CustomerException;
import com.example.photo_system.service.VideoService;

import jakarta.annotation.Resource;

/**
 * 视频管理接口
 */
@RestController
@RequestMapping("/video")
public class VideoController {

    @Resource
    VideoService videoService;

    @PostMapping("/upload")
    public Result upload(@RequestParam("file") MultipartFile file,
                         @RequestParam Long albumId,
                         @RequestParam(required = false) String videoDesc) {
        if (file == null || file.isEmpty()) {
            throw new CustomerException("400", "上传视频不能为空");
        }
        Video video = videoService.uploadVideo(file, albumId, videoDesc);
        return Result.success(video);
    }

    @GetMapping("/list")
    public Result list(@RequestParam Long albumId) {
        return Result.success(videoService.selectAllVideo(albumId));
    }

    @GetMapping("/search")
    public Result search(@RequestParam Long albumId, @RequestParam String videoName) {
        return Result.success(videoService.searchByVideoName(albumId, videoName));
    }

    @GetMapping("/{videoId}")
    public Result detail(@PathVariable Long videoId) {
        return Result.success(videoService.selectByVideoId(videoId));
    }

    @GetMapping("/count")
    public Result count(@RequestParam Long albumId) {
        return Result.success(videoService.countVideoByAlbumId(albumId));
    }

    @GetMapping("/sum-size")
    public Result sumSize(@RequestParam Long albumId) {
        return Result.success(videoService.sumVideoSizeByAlbumId(albumId));
    }

    @DeleteMapping("/{videoId}")
    public Result delete(@PathVariable Long videoId) {
        videoService.softDeleteVideo(videoId);
        return Result.success();
    }

    @DeleteMapping("/batch")
    public Result deleteBatch(@RequestBody List<Long> ids) {
        List<Video> videoList = new ArrayList<>();
        if (ids != null) {
            for (Long id : ids) {
                Video v = new Video();
                v.setVideoId(id);
                videoList.add(v);
            }
        }
        videoService.softDeleteVideoBatch(videoList);
        return Result.success();
    }

    @GetMapping("/recycle")
    public Result recycleList(@RequestParam Long albumId) {
        return Result.success(videoService.selectDeletedVideos(albumId));
    }

    @GetMapping("/recycle/count")
    public Result recycleCount(@RequestParam Long albumId) {
        return Result.success(videoService.numberInRecycled(albumId));
    }

    @PutMapping("/restore/{videoId}")
    public Result restore(@PathVariable Long videoId) {
        videoService.restoreVideo(videoId);
        return Result.success();
    }

    @PutMapping("/restore/batch")
    public Result restoreBatch(@RequestBody List<Long> ids) {
        videoService.restoreVideos(ids);
        return Result.success();
    }

    @PutMapping("/restore/all")
    public Result restoreAll(@RequestParam Long albumId) {
        videoService.restoreAllByAlbumId(albumId);
        return Result.success();
    }

    @DeleteMapping("/permanent/{videoId}")
    public Result permanentDelete(@PathVariable Long videoId) {
        videoService.physicallyDeleteVideo(videoId);
        return Result.success();
    }

    @DeleteMapping("/permanent/batch")
    public Result permanentDeleteBatch(@RequestBody List<Long> ids) {
        videoService.physicallyDeleteVideos(ids);
        return Result.success();
    }

    @DeleteMapping("/recycle/clear")
    public Result clearRecycleBin(@RequestParam Long albumId) {
        videoService.clearRecycleBin(albumId);
        return Result.success();
    }
}
