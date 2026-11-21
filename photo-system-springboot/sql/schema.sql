-- ============================================================
-- 相册管理系统 photo_system 数据库初始化脚本
-- 说明：密码当前为明文存储（教学项目）。生产环境请改用 BCrypt 等加密。
-- ============================================================

CREATE DATABASE IF NOT EXISTS photo_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE photo_system;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
    user_id   BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    user_name VARCHAR(64)  NOT NULL COMMENT '账号',
    password  VARCHAR(255) NOT NULL COMMENT '密码',
    nick_name VARCHAR(64)  DEFAULT NULL COMMENT '昵称',
    email     VARCHAR(128) DEFAULT NULL COMMENT '邮箱',
    avatar    VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    role      VARCHAR(20)  DEFAULT 'GUEST' COMMENT '角色：ADMIN/GUEST',
    PRIMARY KEY (user_id),
    UNIQUE KEY uk_user_name (user_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 相册表
CREATE TABLE IF NOT EXISTS album (
    album_id        BIGINT       NOT NULL AUTO_INCREMENT COMMENT '相册ID',
    user_id         BIGINT       NOT NULL COMMENT '所属用户',
    album_name      VARCHAR(128) NOT NULL COMMENT '相册名',
    create_time     DATETIME     DEFAULT NULL COMMENT '创建时间',
    album_desc      VARCHAR(255) DEFAULT NULL COMMENT '相册描述',
    upload_time     DATETIME     DEFAULT NULL COMMENT '最后上传时间',
    album_size_byte BIGINT       DEFAULT 0 COMMENT '相册大小(字节)',
    storage         VARCHAR(255) DEFAULT NULL COMMENT '磁盘相对路径',
    delete_at       DATETIME     DEFAULT NULL COMMENT '软删除时间(非空表示在回收站)',
    PRIMARY KEY (album_id),
    KEY idx_album_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='相册表';

-- 照片表
CREATE TABLE IF NOT EXISTS photo (
    photo_id        BIGINT       NOT NULL AUTO_INCREMENT COMMENT '照片ID',
    album_id        BIGINT       NOT NULL COMMENT '所属相册',
    photo_name      VARCHAR(255) DEFAULT NULL COMMENT '原始文件名',
    photo_url       VARCHAR(255) DEFAULT NULL COMMENT '访问URL',
    photo_desc      VARCHAR(255) DEFAULT NULL COMMENT '描述',
    upload_time     DATETIME     DEFAULT NULL COMMENT '上传时间',
    photo_size_byte BIGINT       DEFAULT 0 COMMENT '大小(字节)',
    width           INT          DEFAULT 0 COMMENT '宽',
    height          INT          DEFAULT 0 COMMENT '高',
    delete_at       DATETIME     DEFAULT NULL COMMENT '软删除时间',
    storage         VARCHAR(255) DEFAULT NULL COMMENT '磁盘相对路径',
    extension       VARCHAR(20)  DEFAULT NULL COMMENT '扩展名',
    PRIMARY KEY (photo_id),
    KEY idx_photo_album (album_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='照片表';

-- 视频表
CREATE TABLE IF NOT EXISTS video (
    video_id        BIGINT       NOT NULL AUTO_INCREMENT COMMENT '视频ID',
    album_id        BIGINT       NOT NULL COMMENT '所属相册',
    video_name      VARCHAR(255) DEFAULT NULL COMMENT '原始文件名',
    video_url       VARCHAR(255) DEFAULT NULL COMMENT '访问URL',
    video_desc      VARCHAR(255) DEFAULT NULL COMMENT '描述',
    upload_time     DATETIME     DEFAULT NULL COMMENT '上传时间',
    video_size_byte BIGINT       DEFAULT 0 COMMENT '大小(字节)',
    width           INT          DEFAULT 0 COMMENT '宽',
    height          INT          DEFAULT 0 COMMENT '高',
    delete_at       DATETIME     DEFAULT NULL COMMENT '软删除时间',
    storage         VARCHAR(255) DEFAULT NULL COMMENT '磁盘相对路径',
    extension       VARCHAR(20)  DEFAULT NULL COMMENT '扩展名',
    PRIMARY KEY (video_id),
    KEY idx_video_album (album_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='视频表';

-- 公告表
CREATE TABLE IF NOT EXISTS notice (
    notice_id   BIGINT       NOT NULL AUTO_INCREMENT COMMENT '公告ID',
    title       VARCHAR(255) DEFAULT NULL COMMENT '标题',
    content     TEXT         COMMENT '内容',
    create_time DATETIME     DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (notice_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- 简介表
CREATE TABLE IF NOT EXISTS introduction (
    introduction_id BIGINT       NOT NULL AUTO_INCREMENT COMMENT '简介ID',
    user_id         BIGINT       DEFAULT NULL COMMENT '所属用户',
    img             VARCHAR(255) DEFAULT NULL COMMENT '图片URL',
    title           VARCHAR(255) DEFAULT NULL COMMENT '标题',
    content         TEXT         COMMENT '内容',
    create_time     DATETIME     DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (introduction_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='简介表';

-- 初始管理员账号：admin / admin
INSERT INTO `user` (user_name, password, nick_name, email, role)
SELECT 'admin', 'admin', '管理员', 'admin@example.com', 'ADMIN'
WHERE NOT EXISTS (SELECT 1 FROM `user` WHERE user_name = 'admin');
