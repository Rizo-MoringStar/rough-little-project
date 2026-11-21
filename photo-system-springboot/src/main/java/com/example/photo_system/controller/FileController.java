package com.example.photo_system.controller;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.photo_system.common.FileUploadResult;
import com.example.photo_system.common.Result;
import com.example.photo_system.exception.CustomerException;
import com.example.photo_system.service.FileService;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Dict;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/files")
public class FileController {

    @Resource
    FileService fileService;

    /**
     * 下载任意已落盘的文件（相对 uploadRoot 的多级路径）
     * 例如 GET /files/download/user_1/album_xxx/photo/xxx.jpg
     */
    @GetMapping("/download/{*path}")
    public void download(@PathVariable("path") String path, HttpServletResponse response) throws IOException {
        String absolutePath = fileService.getAbsolutePath(path);
        Path file = Paths.get(absolutePath);
        if (!Files.exists(file) || !Files.isRegularFile(file)) {
            throw new CustomerException("404", "文件不存在");
        }
        String fileName = file.getFileName().toString();
        response.setContentType(fileService.getContentType(fileName));
        response.setHeader("Content-Disposition",
                "inline; filename=\"" + URLEncoder.encode(fileName, StandardCharsets.UTF_8) + "\"");
        Files.copy(file, response.getOutputStream());
    }

    /**
     * 通用文件上传，返回可直接访问的 URL
     */
    @PostMapping("/upload")
    public Result upload(@RequestParam("file") MultipartFile file) {
        FileUploadResult r = fileService.uploadCommon(file);
        return Result.success(r.getUrl());
    }

    /**
     * wangEditor 富文本图片上传专用返回格式
     */
    @PostMapping("/wang/upload")
    public Map<String, Object> wangEditorUpload(@RequestParam("file") MultipartFile file) {
        FileUploadResult r = fileService.uploadCommon(file);
        Map<String, Object> resMap = new HashMap<>();
        resMap.put("errno", 0);
        resMap.put("data", CollUtil.newArrayList(Dict.create().set("url", r.getUrl())));
        return resMap;
    }
}
