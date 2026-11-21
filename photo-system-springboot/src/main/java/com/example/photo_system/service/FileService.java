package com.example.photo_system.service;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import javax.imageio.ImageIO;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.photo_system.exception.CustomerException;
import com.example.photo_system.common.AlbumStats;
import com.example.photo_system.common.FileUploadResult;

import jakarta.annotation.PostConstruct;

@Service
public class FileService {

    private static final Logger log = LoggerFactory.getLogger(FileService.class);

    private static final String DIR_PHOTO = "photo";
    private static final String DIR_VIDEO = "video";

    @Value("${file.upload-root}")
    private String uploadRoot;

    private String normalizeRoot() {
        String root = uploadRoot == null ? "" : uploadRoot.replace("\\", "/");
        return root.endsWith("/") ? root : root + "/";
    }

    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(Paths.get(normalizeRoot()));
            //normalizeRoot()规范路径，然后成为path对象，调用createDirectories（Path）创建父目录
            log.info("uploadRoot 就绪：{}", normalizeRoot());
        } catch (IOException e) {
            log.error("初始化 uploadRoot 失败：{}", uploadRoot, e);
        }
    }

    public String createAlbumDir(Long userId) {
        return createAlbumDir(userId, UUID.randomUUID().toString().replace("-", ""));
    }
    //调用重载方法
    public String createAlbumDir(Long userId, String albumUUID) {
        if (userId == null) {
            throw new CustomerException("400", "userId 不能为空");
        }
        String userDir = "user_" + userId;
        String albumDir = userDir + "/album_" + albumUUID;

        createDir(userDir);
        createDir(albumDir);
        createDir(albumDir + "/" + DIR_PHOTO);
        createDir(albumDir + "/" + DIR_VIDEO);
        return albumDir;
    }

    //递归创建目录（相对路径）
    private void createDir(String relativeKey) {
        if (relativeKey == null || relativeKey.isBlank()) return;
        Path p = Paths.get(resolvePath(relativeKey));
        try {
            Files.createDirectories(p);
        } catch (IOException e) {
            throw new CustomerException("500", "创建目录失败：" + p);
        }
    }

    /**
     * 补齐相册下的 photo/ 和 video/ 目录（相册目录已存在时可单独调用）
     */
    public void initAlbumSubDirs(String albumStorage) {
        String root = normalizeStorage(albumStorage);
        if (root.isBlank()) {
            throw new CustomerException("400", "albumStorage 不能为空");
        }
        createDir(root);
        createDir(root + "/" + DIR_PHOTO);
        createDir(root + "/" + DIR_VIDEO);
    }

    /* ==================== 上传 ==================== */

    /**
     * 上传照片到 albumStorage/photo/，自动补齐目录，返回完整信息
     */
    public FileUploadResult uploadPhoto(MultipartFile file, String albumStorage) {
        String root = normalizeStorage(albumStorage);
        if (root.isBlank()) {
            throw new CustomerException("400", "albumStorage 不能为空");
        }
        createDir(root + "/" + DIR_PHOTO);
        return saveFile(file, root + "/" + DIR_PHOTO, true);
    }

    /**
     * 上传视频到 albumStorage/video/，自动补齐目录，返回完整信息
     */
    public FileUploadResult uploadVideo(MultipartFile file, String albumStorage) {
        String root = normalizeStorage(albumStorage);
        if (root.isBlank()) {
            throw new CustomerException("400", "albumStorage 不能为空");
        }
        createDir(root + "/" + DIR_VIDEO);
        return saveFile(file, root + "/" + DIR_VIDEO, false);
    }

    /**
     * 通用上传（富文本/公告/其他杂项文件），落到 common/ 目录
     */
    public FileUploadResult uploadCommon(MultipartFile file) {
        return saveFile(file, "common", true);
    }

    /**
     * 通用上传：落到 albumStorage/photo（isImage=true）或 albumStorage/video
     * 上传成功后一次返回 上传信息 + 相册实时统计，方便前端刷新
     */
    public FileUploadResult uploadPhotoAndStats(MultipartFile file, String albumStorage) {
        return uploadPhoto(file, albumStorage);
    }

    /* ==================== 统计 ==================== */

    /**
     * 获取相册实时统计：目录路径、总大小、photo/video 子目录路径与大小、照片数/视频数
     */
    public AlbumStats getAlbumStats(String albumStorage) {
        String root = normalizeStorage(albumStorage);
        if (root.isBlank()) {
            throw new CustomerException("400", "albumStorage 不能为空");
        }

        String photoDir = root + "/" + DIR_PHOTO;
        String videoDir = root + "/" + DIR_VIDEO;

        AlbumStats stats = new AlbumStats();
        stats.setAlbumStorage(root);
        stats.setAlbumPath(resolvePath(root));
        stats.setAlbumSize(getDirectorySize(root));

        stats.setPhotoDir(photoDir);
        stats.setPhotoPath(resolvePath(photoDir));
        stats.setPhotoSize(getDirectorySize(photoDir));
        stats.setPhotoCount(countFiles(photoDir));

        stats.setVideoDir(videoDir);
        stats.setVideoPath(resolvePath(videoDir));
        stats.setVideoSize(getDirectorySize(videoDir));
        stats.setVideoCount(countFiles(videoDir));

        return stats;
    }

    /** 统计目录（含子目录）总字节数 */
    public long getDirectorySize(String relativeKey) {
        Path dir = Paths.get(resolvePath(relativeKey));
        if (!Files.exists(dir) || !Files.isDirectory(dir)) {
            return 0L;
        }
        try (Stream<Path> walk = Files.walk(dir)) {
            return walk.filter(Files::isRegularFile)
                       .mapToLong(p -> {
                           try { return Files.size(p); } catch (IOException ignore) { return 0L; }
                       })
                       .sum();
        } catch (IOException e) {
            log.error("统计目录大小失败：{}", dir, e);
            return 0L;
        }
    }

    /** 统计目录下的文件数量（不递归，photo/ 和 video/ 内部就是一层） */
    public int countFiles(String relativeKey) {
        Path dir = Paths.get(resolvePath(relativeKey));
        if (!Files.exists(dir) || !Files.isDirectory(dir)) {
            return 0;
        }
        try (Stream<Path> walk = Files.walk(dir, 1)) {
            return (int) walk.filter(Files::isRegularFile).count();
        } catch (IOException e) {
            log.error("统计文件数量失败：{}", dir, e);
            return 0;
        }
    }

    /* ==================== 路径 ==================== */

    /** 返回绝对路径（相对路径 → uploadRoot + key），并防止路径穿越 */
    public String getAbsolutePath(String relativeKey) {
        String rel = normalizeStorage(relativeKey);
        Path root = Paths.get(normalizeRoot()).normalize();
        Path resolved = root.resolve(rel).normalize();
        if (!resolved.startsWith(root)) {
            throw new CustomerException("403", "非法的文件路径");
        }
        return resolved.toString();
    }

    /** 相册目录绝对路径（等价于 getAbsolutePath(albumStorage)） */
    public String getAlbumPath(String albumStorage) {
        return resolvePath(normalizeStorage(albumStorage));
    }

    public boolean exists(String relativeKey) {
        return Files.exists(Paths.get(resolvePath(relativeKey)));
    }

    /** 根据文件名返回 MIME 类型（用于下载响应头） */
    public String getContentType(String filename) {
        return detectMimeType(detectExtension(filename == null ? "" : filename));
    }

    /* ==================== 删除（保留原有语义） ==================== */

    public void deleteFiles(List<String> keys) {
        if (keys == null || keys.isEmpty()) return;
        for (String key : keys) {
            try {
                deleteFile(key);
            } catch (Exception e) {
                log.error("删除文件失败：{}", key, e);
            }
        }
    }

    public void deleteFile(String key) {
        if (key == null || key.isBlank()) return;
        String filePath = resolvePath(normalizeStorage(key));
        File file = new File(filePath);
        if (!file.exists()) {
            log.warn("文件不存在，跳过：{}", filePath);
            return;
        }
        if (file.isDirectory()) {
            log.warn("目标是目录，跳过：{}", filePath);
            return;
        }
        if (!file.delete()) {
            log.error("文件删除失败：{}", filePath);
        }
    }

    public void deleteDirectory(String key) {
        if (key == null || key.isBlank()) return;
        String dirPath = resolvePath(normalizeStorage(key));
        File dir = new File(dirPath);
        if (!dir.exists()) {
            log.warn("目录不存在，跳过：{}", dirPath);
            return;
        }
        if (!dir.isDirectory()) {
            log.warn("目标不是目录，按文件删除：{}", dirPath);
            deleteFile(key);
            return;
        }
        try {
            deleteRecursively(dir);
            log.info("目录已删除：{}", dirPath);
        } catch (Exception e) {
            log.error("删除目录失败：{}", dirPath, e);
        }
    }

    private void deleteRecursively(File dir) {
        File[] files = dir.listFiles();
        if (files != null) {
            for (File f : files) {
                if (f.isDirectory()) {
                    deleteRecursively(f);
                } else if (!f.delete()) {
                    log.warn("文件删除失败：{}", f.getAbsolutePath());
                }
            }
        }
        if (!dir.delete()) {
            log.warn("目录删除失败：{}", dir.getAbsolutePath());
        }
    }

    /* ==================== 私有工具 ==================== */

    /** 核心保存逻辑 */
    private FileUploadResult saveFile(MultipartFile file, String relativeDir, boolean isImage) {
        if (file == null || file.isEmpty()) {
            throw new CustomerException("400", "上传文件不能为空");
        }
        String dir = normalizeStorage(relativeDir);
        createDir(dir);

        String original = file.getOriginalFilename() == null ? "file" : file.getOriginalFilename();
        original = original.replaceAll("[/\\\\]", "_");
        String extension = detectExtension(original);
        String fileName = System.currentTimeMillis() + "_"
                + UUID.randomUUID().toString().replace("-", "").substring(0, 8)
                + extension;

        String relativeKey = dir + "/" + fileName;
        Path target = Paths.get(resolvePath(relativeKey));
        try {
            file.transferTo(target);
        } catch (IOException e) {
            throw new CustomerException("500", "保存文件失败：" + e.getMessage());
        }

        FileUploadResult r = new FileUploadResult();
        r.setStorage(relativeKey);
        r.setFileName(fileName);
        r.setOriginalName(original);
        r.setExtension(extension);
        r.setMimeType(detectMimeType(extension));
        r.setSize(file.getSize());
        r.setUrl("/files/download/" + encodePath(relativeKey));
        r.setUploadTime(LocalDateTime.now());

        // 图片读取宽高；视频暂留 0（需额外依赖，见文末说明）
        if (isImage) {
            try {
                BufferedImage img = ImageIO.read(target.toFile());
                if (img != null) {
                    r.setWidth(img.getWidth());
                    r.setHeight(img.getHeight());
                }
            } catch (Exception e) {
                log.warn("读取图片宽高失败：{}", target, e);
            }
        }
        return r;
    }



    /** storage 统一为"相对 uploadRoot、去首尾 /、反斜杠转 /"的形式，兼容历史绝对路径 */
    public String normalizeStorage(String storage) {
        if (storage == null || storage.isBlank()) return "";
        String s = storage.replace("\\", "/");
        String root = normalizeRoot();
        if (s.startsWith(root)) {
            s = s.substring(root.length());
        }
        while (s.startsWith("/")) s = s.substring(1);
        while (s.endsWith("/")) s = s.substring(0, s.length() - 1);
        return s;
    }

    /** 相对路径 → 绝对路径 */
    private String resolvePath(String key) {
        String root = normalizeRoot();
        String k = key == null ? "" : key.replace("\\", "/");
        if (k.startsWith("/")) k = k.substring(1);
        return root + k;
    }

    /** 提取扩展名（小写、带点）；无扩展名返回 "" */
    private String detectExtension(String filename) {
        int dot = filename.lastIndexOf('.');
        if (dot < 0 || dot == filename.length() - 1) return "";
        return filename.substring(dot).toLowerCase();
    }

    /** 扩展名 → MIME */
    private String detectMimeType(String ext) {
        if (ext == null || ext.isBlank()) return "application/octet-stream";
        return switch (ext) {
            case ".jpg", ".jpeg" -> "image/jpeg";
            case ".png" -> "image/png";
            case ".gif" -> "image/gif";
            case ".bmp" -> "image/bmp";
            case ".webp" -> "image/webp";
            case ".mp4" -> "video/mp4";
            case ".mov" -> "video/quicktime";
            case ".avi" -> "video/x-msvideo";
            case ".mkv" -> "video/x-matroska";
            case ".webm" -> "video/webm";
            default -> "application/octet-stream";
        };
    }

    /** 按段 URL 编码，保留 /，用于拼接下载地址 */
    private String encodePath(String path) {
        StringBuilder sb = new StringBuilder();
        for (String p : path.split("/")) {
            if (p.isEmpty()) continue;
            if (sb.length() > 0) sb.append("/");
            sb.append(URLEncoder.encode(p, StandardCharsets.UTF_8).replace("+", "%20"));
        }
        return sb.toString();
    }
}