package com.example.photo_system.service.serviceImpl;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.photo_system.common.FileUploadResult;
import com.example.photo_system.entity.Album;
import com.example.photo_system.entity.User;
import com.example.photo_system.entity.Video;
import com.example.photo_system.exception.CustomerException;
import com.example.photo_system.mapper.AlbumMapper;
import com.example.photo_system.mapper.VideoMapper;
import com.example.photo_system.service.FileService;
import com.example.photo_system.service.VideoService;
import com.example.photo_system.utils.TokenUtils;

import jakarta.annotation.Resource;

@Service
public class VideoServiceImpl implements VideoService {
     @Resource
    VideoMapper videoMapper;
    @Resource
    AlbumMapper albumMapper;
    @Resource
    FileService fileService;

    /**
     * 新增视频
     * 说明：文件本身由 Controller/FileService 先落盘，并把 storage/videoUrl 塞进 Video，
     *      这里只做业务校验 + 补字段 + 入库。
     */
    public void addVideo(Video video) {
        User currentUser = TokenUtils.getCurrentUser();
        if (currentUser == null) {
            throw new CustomerException("401", "未登录");
        }

        // 校验相册存在（且未被软删）
        Album album = albumMapper.selectByAlbumId(video.getAlbumId());
        if (album == null) {
            throw new CustomerException("404", "相册不存在或已删除");
        }

        // 补全默认字段
        if (video.getUploadTime() == null) {
            video.setUploadTime(LocalDateTime.now());
        }
        if (video.getVideoSizeByte() == null) {
            video.setVideoSizeByte(0L);
        }

        videoMapper.addVideo(video);
    }

    public Video uploadVideo(MultipartFile file, Long albumId, String videoDesc) {
        User currentUser = TokenUtils.getCurrentUser();
        if (currentUser == null) {
            throw new CustomerException("401", "未登录");
        }
        if (file == null || file.isEmpty()) {
            throw new CustomerException("400", "上传视频不能为空");
        }
        Album album = albumMapper.selectByAlbumId(albumId);
        if (album == null) {
            throw new CustomerException("404", "相册不存在或已删除");
        }
        if (album.getStorage() == null || album.getStorage().isBlank()) {
            throw new CustomerException("500", "相册存储路径为空");
        }

        FileUploadResult r = fileService.uploadVideo(file, album.getStorage());

        Video video = new Video();
        video.setAlbumId(albumId);
        video.setVideoName(r.getOriginalName());
        video.setVideoUrl(r.getUrl());
        video.setVideoDesc(videoDesc);
        video.setUploadTime(r.getUploadTime());
        video.setVideoSizeByte(r.getSize());
        video.setWidth(r.getWidth());
        video.setHeight(r.getHeight());
        video.setStorage(r.getStorage());
        video.setExtension(r.getExtension());
        videoMapper.addVideo(video);
        return video;
    }

    public List<Video> selectAllVideo(Long albumId) {
        return videoMapper.selectAllVideo(albumId);
    }

    public List<Video> searchByVideoName(Long albumId, String videoName) {
        return videoMapper.selectByVideoName(albumId, videoName);
    }

    public Video selectByVideoId(Long videoId) {
        return videoMapper.selectByVideoId(videoId);
    }

    public int countVideoByAlbumId(Long albumId) {
        return videoMapper.countVideoByAlbumId(albumId);
    }

    public long sumVideoSizeByAlbumId(Long albumId) {
        // Mapper 中已用 IFNULL(...,0)，返回不会为 null
        return videoMapper.sumVideoSizeByAlbumId(albumId);
    }

    // ------------------------------------------------------------------
    // 软删除（进回收站）
    // ------------------------------------------------------------------

    public void softDeleteVideo(Long videoId) {
        // 校验存在
        Video video = videoMapper.selectByVideoId(videoId);
        if (video == null) {
            throw new CustomerException("404", "视频不存在或已删除");
        }
        videoMapper.softDeleteVideo(videoId);
    }

    public void softDeleteVideoBatch(List<Video> videoList) {
        if (videoList == null || videoList.isEmpty()) {
            return;
        }
        for (Video video : videoList) {
            this.softDeleteVideo(video.getVideoId());
        }
    }

    // ------------------------------------------------------------------
    // 回收站查询
    // ------------------------------------------------------------------

    public List<Video> selectDeletedVideos(Long albumId) {
        return videoMapper.selectDeletedByAlbumId(albumId);
    }

    public int numberInRecycled(Long albumId) {
        return videoMapper.countDeletedByAlbumId(albumId);
    }

    // ------------------------------------------------------------------
    // 恢复
    // ------------------------------------------------------------------

    public void restoreVideo(Long videoId) {
        // 校验该视频确实在回收站
        Video video = videoMapper.selectDeletedByVideoId(videoId);
        if (video == null) {
            throw new CustomerException("404", "视频不存在或未在回收站");
        }
        // 防止"孤儿数据"：所属相册若也已被软删，需先恢复相册
        if (albumMapper.selectByAlbumId(video.getAlbumId()) == null) {
            throw new CustomerException("400", "所属相册已删除，请先恢复相册");
        }
        videoMapper.restoreVideoId(videoId);
    }

    public void restoreVideos(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        for (Long id : ids) {
            this.restoreVideo(id);
        }
    }

    public void restoreAllByAlbumId(Long albumId) {
        // 相册必须存在
        if (albumMapper.selectByAlbumId(albumId) == null) {
            throw new CustomerException("404", "相册不存在或已删除");
        }
        videoMapper.restoreAllVideoByAlbumId(albumId);
    }

    // ------------------------------------------------------------------
    // 物理删除（彻底删除）
    // ------------------------------------------------------------------

    public void physicallyDeleteVideo(Long videoId) {
        // 只删已软删除的，防止误删正常数据
        Video video = videoMapper.selectDeletedByVideoId(videoId);
        if (video == null) {
            throw new CustomerException("404", "视频不存在或未在回收站");
        }

        // 先删数据库
        videoMapper.physicallyDeleteByVideoId(videoId);

        // 再删磁盘文件（FileService 内部已兜底：不存在/失败只记日志，不抛异常）
        if (video.getStorage() != null && !video.getStorage().isBlank()) {
            fileService.deleteFile(video.getStorage());
        }
    }

    /**
     * 批量物理删除：逐条校验回收站状态 → 收集 storage →
     * 逐条删库（VideoMapper 无批量物理删除 SQL）→ 最后统一批量删盘
     */
    public void physicallyDeleteVideos(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }

        List<Long> validIds = new ArrayList<>();
        List<String> storages = new ArrayList<>();

        for (Long id : ids) {
            Video video = videoMapper.selectDeletedByVideoId(id);
            // 跳过不在回收站的 id（防止误删正常数据），也可按业务需求改为抛异常
            if (video == null) {
                continue;
            }
            validIds.add(id);
            if (video.getStorage() != null && !video.getStorage().isBlank()) {
                storages.add(video.getStorage());
            }
        }

        if (validIds.isEmpty()) {
            return;
        }

        // 先删数据库（VideoMapper 只有单条物理删除，逐条删）
        for (Long id : validIds) {
            videoMapper.physicallyDeleteByVideoId(id);
        }

        // 再批量删磁盘文件
        fileService.deleteFiles(storages);
    }

    /**
     * 清空某相册回收站：先查出回收站视频收集 storage → 先清库 → 再批量删盘
     */
    public void clearRecycleBin(Long albumId) {
        List<Video> deletedList = videoMapper.selectDeletedByAlbumId(albumId);

        List<String> storages = new ArrayList<>();
        if (deletedList != null) {
            for (Video video : deletedList) {
                if (video.getStorage() != null && !video.getStorage().isBlank()) {
                    storages.add(video.getStorage());
                }
            }
        }

        // 先清数据库
        videoMapper.deleteAllInRecycle(albumId);

        // 再批量删磁盘文件
        fileService.deleteFiles(storages);
    }
}
