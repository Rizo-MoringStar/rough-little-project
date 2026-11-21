package com.example.photo_system.mapper;

import com.example.photo_system.entity.Photo;

import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper 
public interface PhotoMapper {
    //增加照片
    @Insert("INSERT INTO photo(album_id,photo_name,photo_url,photo_desc,upload_time,photo_size_byte,width,height,delete_at,storage,extension) "+
            "VALUES (#{albumId},#{photoName},#{photoUrl},#{photoDesc},#{uploadTime},#{photoSizeByte},#{width},#{height},#{deleteAt},#{storage},#{extension})")
    @Options(useGeneratedKeys = true, keyProperty = "photoId")
    public int addPhoto(Photo photo);

    /* 常规查询（自动/手动过滤软删除）  */

    //查某相册下的全部照片（按上传时间倒序）
    @Select("SELECT * FROM photo " +
            "WHERE album_id = #{albumId} AND delete_at IS NULL " +
            "ORDER BY upload_time DESC")
    List<Photo> selectByAlbumId(@Param("albumId") Long albumId);

    //按照片名模糊查询某相册下的照片
    @Select("SELECT * FROM photo " +
        "WHERE album_id = #{albumId} " +
        "  AND photo_name LIKE CONCAT('%', #{keyword}, '%') " +
        "  AND delete_at IS NULL " +
        "ORDER BY upload_time DESC")
    List<Photo> searchByPhotoName(@Param("albumId") Long albumId,
                                  @Param("keyword") String keyword);

    /**
     * 按 id 查单张照片（排除已软删除）
     */
    @Select("SELECT * FROM photo WHERE photo_id = #{photoId} AND delete_at IS NULL")
    Photo selectActiveById(@Param("photoId") Long photoId);

    /**
     * 统计某相册下照片数量（排除已软删除）
     */
    @Select("SELECT COUNT(*) FROM photo WHERE album_id = #{albumId} AND delete_at IS NULL")
    int countByAlbumId(@Param("albumId") Long albumId);

    /**
     * 统计某相册下照片占用总字节数
     */
    @Select("SELECT IFNULL(SUM(photo_size_byte), 0) FROM photo " +
            "WHERE album_id = #{albumId} AND delete_at IS NULL")
    long sumSizeByAlbumId(@Param("albumId") Long albumId);

    /**
     * 按扩展名统计（例如：某相册下有多少 jpg）
     */
    @Select("SELECT COUNT(*) FROM photo " +
            "WHERE album_id = #{albumId} " +
            "  AND extension = #{extension} " +
            "  AND delete_at IS NULL")
    int countByExtension(@Param("albumId") Long albumId,
                          @Param("extension") String extension);

    /*  回收站：查询已软删除的照片 
     * 查某相册的回收站（已软删除的照片，按删除时间倒序）
     */
    @Select("SELECT * FROM photo " +
            "WHERE album_id = #{albumId} AND delete_at IS NOT NULL " +
            "ORDER BY delete_at DESC")
    List<Photo> selectDeletedByAlbumId(@Param("albumId") Long albumId);

    /**
     * 按 id 查一条已软删除的照片（恢复前校验用）
     */
    @Select("SELECT * FROM photo WHERE photo_id = #{photoId} AND delete_at IS NOT NULL")
    Photo selectDeletedById(@Param("photoId") Long photoId);

    /**
     * 统计某相册回收站数量
     */
    @Select("SELECT COUNT(*) FROM photo " +
            "WHERE album_id = #{albumId} AND delete_at IS NOT NULL")
    int countDeletedByAlbumId(@Param("albumId") Long albumId);

    /*  恢复 */

    /**
     * 恢复单张照片（从回收站还原）
     */
    @Update("UPDATE photo SET delete_at = NULL " +
            "WHERE photo_id = #{photoId} AND delete_at IS NOT NULL")
    int restoreById(@Param("photoId") Long photoId);

    /**
     * 批量恢复
     */
    @Update("<script>" +
            "UPDATE photo SET delete_at = NULL " +
            "WHERE delete_at IS NOT NULL AND photo_id IN " +
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>" +
            //<foreach> 把 List 里的每个元素拼成逗号分隔的 SQL 片段
            "#{id}" +
            "</foreach>" +
            "</script>")
    int restoreByIds(@Param("ids") List<Long> ids);

    /**
     * 恢复某相册下所有已软删除的照片
     */
    @Update("UPDATE photo SET delete_at = NULL " +
            "WHERE album_id = #{albumId} AND delete_at IS NOT NULL")
    int restoreAllByAlbumId(@Param("albumId") Long albumId);

    /*  彻底删除（物理删除）*/

    /**
     * 物理删除单张（只删已软删除的，防止误删正常数据）
     */
    @Delete("DELETE FROM photo WHERE photo_id = #{photoId} AND delete_at IS NOT NULL")
    int physicallyDeleteById(@Param("photoId") Long photoId);

    /**
     * 批量物理删除
     */
    @Delete("<script>" +
            "DELETE FROM photo " +
            "WHERE delete_at IS NOT NULL AND photo_id IN " +
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            "</script>")
    int physicallyDeleteByIds(@Param("ids") List<Long> ids);

    /**
     * 清空某相册的回收站
     */
    @Delete("DELETE FROM photo " +
            "WHERE album_id = #{albumId} AND delete_at IS NOT NULL")
    int clearRecycleBin(@Param("albumId") Long albumId);

    /*  物理删除整张相册时用（相册删除时连带清理） */

    /**
     * 物理删除某相册下的所有照片（相册彻底删除时调用）
     */
    @Delete("DELETE FROM photo WHERE album_id = #{albumId}")
    int physicallyDeleteAllByAlbumId(@Param("albumId") Long albumId);

    /**
     * 软删除某相册下的所有照片（相册软删除时调用）
     */
    @Update("UPDATE photo SET delete_at = NOW() " +
            "WHERE album_id = #{albumId} AND delete_at IS NULL")
    int softDeleteAllByAlbumId(@Param("albumId") Long albumId);

    //软删除一张照片
    @Update("UPDATE photo SET delete_at=NOW() "+
            "WHERE photo_id=#{photoId} AND delete_at IS NULL") 
    int softDeletePhotoById(@Param("photoId") Long photoId );
}
