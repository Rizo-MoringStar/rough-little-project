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

import com.example.photo_system.common.Result;
import com.example.photo_system.entity.Album;
import com.example.photo_system.entity.User;
import com.example.photo_system.service.AlbumService;
import com.example.photo_system.utils.TokenUtils;

import jakarta.annotation.Resource;

/**
 * 相册管理接口
 */
@RestController
@RequestMapping("/album")
public class AlbumController {

    @Resource
    AlbumService albumService;

    @PostMapping("/add")
    public Result add(@RequestBody Album album) {
        albumService.addAlbum(album);
        return Result.success();
    }

    @GetMapping("/list")
    public Result list() {
        return Result.success(albumService.selectAllAlbum());
    }

    @GetMapping("/{albumId}")
    public Result detail(@PathVariable Long albumId) {
        return Result.success(albumService.selectByAlbumId(albumId));
    }

    @GetMapping("/search")
    public Result search(@RequestParam(required = false) String albumName) {
        User user = TokenUtils.getCurrentUser();
        return Result.success(albumService.selectByFuzzyAlbumname(user == null ? null : user.getUserId(), albumName));
    }

    @GetMapping("/count")
    public Result count() {
        User user = TokenUtils.getCurrentUser();
        return Result.success(albumService.countAlbum(user == null ? null : user.getUserId()));
    }

    @GetMapping("/sum-size")
    public Result sumSize() {
        User user = TokenUtils.getCurrentUser();
        return Result.success(albumService.sumAllAlbumByte(user == null ? null : user.getUserId()));
    }

    @PutMapping("/name")
    public Result updateName(@RequestParam Long albumId, @RequestParam String albumName) {
        albumService.updateAlbumName(albumId, albumName);
        return Result.success();
    }

    @PutMapping("/desc")
    public Result updateDesc(@RequestParam Long albumId, @RequestParam String albumDesc) {
        albumService.updateAlbumDesc(albumId, albumDesc);
        return Result.success();
    }

    @DeleteMapping("/{albumId}")
    public Result softDelete(@PathVariable Long albumId) {
        albumService.softDeleteAlbum(albumId);
        return Result.success();
    }

    @DeleteMapping("/batch")
    public Result softDeleteBatch(@RequestBody List<Long> ids) {
        List<Album> albumList = new ArrayList<>();
        if (ids != null) {
            for (Long id : ids) {
                Album a = new Album();
                a.setAlbumId(id);
                albumList.add(a);
            }
        }
        albumService.softDeleteAlbumBatch(albumList);
        return Result.success();
    }

    @GetMapping("/recycle")
    public Result recycleList() {
        User user = TokenUtils.getCurrentUser();
        return Result.success(albumService.selectDeletedAlbum(user == null ? null : user.getUserId()));
    }

    @GetMapping("/recycle/count")
    public Result recycleCount() {
        User user = TokenUtils.getCurrentUser();
        return Result.success(albumService.numberInRecycled(user == null ? null : user.getUserId()));
    }

    @PutMapping("/restore/{albumId}")
    public Result restore(@PathVariable Long albumId) {
        albumService.restoreAlbum(albumId);
        return Result.success();
    }

    @DeleteMapping("/permanent/{albumId}")
    public Result permanentDelete(@PathVariable Long albumId) {
        albumService.physicallyDeleteAlbum(albumId);
        return Result.success();
    }
}
