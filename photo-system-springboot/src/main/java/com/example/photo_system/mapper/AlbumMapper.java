package com.example.photo_system.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import com.example.photo_system.entity.Album;
@Mapper 
public interface AlbumMapper {

    //查某用户的全部相册（按创建时间倒序，排除已软删除的）
    @Select("SELECT * FROM album " +
            "WHERE user_id = #{userId} AND delete_at IS NULL " +
            "ORDER BY create_time DESC")
    List<Album> selectByUserId(@Param("userId") Long userId);

    //按相册名模糊查询某用户的相册 
    @Select("SELECT * FROM album " +
            "WHERE user_id = #{userId} AND album_name LIKE CONCAT('%', #{albumName}, '%') " +
            "AND delete_at IS NULL " +
            "ORDER BY create_time DESC")    
    List<Album> searchByAlbumName(@Param("userId") Long userId,
                                  @Param("albumName") String albumName);
    
    //根据相册id进行查询
    @Select("SELECT * FROM album WHERE album_id = #{albumId} AND delete_at IS NULL")
    Album selectByAlbumId(@Param("albumId") Long albumId);

    //总相册数量
    @Select("SELECT COUNT(*) FROM album WHERE user_id = #{userId} AND delete_at IS NULL")
    long countByUserId(@Param("userId") Long userId);

    //统计某用户相册占用的总字节数
    @Select("SELECT IFNULL(SUM(album_size_byte), 0) FROM album " +
            "WHERE user_id = #{userId} AND delete_at IS NULL"  )
    long sumSizeByUserId(@Param("userId") Long userId);

    @Insert("INSERT INTO album(user_id,album_name,create_time, album_desc, upload_time,album_size_byte,storage) VALUES(#{userId},#{albumName},#{createTime},#{albumDesc},#{uploadTime}, #{albumSizeByte}, #{storage})")
    @Options(useGeneratedKeys = true, keyProperty = "albumId")//告诉 MyBatis，INSERT 之后把数据库自增的主键值，自动回填到实体对象的 albumId 字段里
    public int addAlbum(Album album);//这个 int 返回值表示 INSERT 语句影响了几行

    @Update("UPDATE album SET delete_at = NOW() WHERE album_id = #{albumId} AND delete_at IS NULL")
    int softDeleteById(@Param("albumId") Long albumId);

    @Update("UPDATE album SET album_name = #{albumName} " +
            "WHERE album_id = #{albumId} AND delete_at IS NULL")
    int updateAlbumName(@Param("albumId") Long albumId,
                        @Param("albumName") String albumName);

    @Update("UPDATE album SET album_desc = #{albumDesc} " +
            "WHERE album_id = #{albumId} AND delete_at IS NULL")
    int updateAlbumDesc(@Param("albumId") Long albumId,
                       @Param("albumDesc") String albumDesc);



    // 查某用户的回收站（已软删除的相册）
     
    @Select("SELECT * FROM album " +
            "WHERE user_id = #{userId} AND delete_at IS NOT NULL " +
            "ORDER BY delete_at DESC")
    List<Album> selectDeletedByUserId(@Param("userId") Long userId);

    //统计回收站数量
    @Select("SELECT COUNT(*) FROM album WHERE user_id = #{userId} AND delete_at IS NOT NULL")
    int countDeletedByUserId(@Param("userId") Long userId);

    // 按 id 查一条已软删除的相册（恢复/物理删除前校验用）
    @Select("SELECT * FROM album WHERE album_id = #{albumId} AND delete_at IS NOT NULL")
    Album selectDeletedById(@Param("albumId") Long albumId);

    //恢复单条相册（从回收站还原）
    @Update("UPDATE album SET delete_at = NULL WHERE album_id = #{albumId} AND delete_at IS NOT NULL")
    int restoreById(@Param("albumId") Long albumId);

    // 物理删除单条（只删已软删除的，防止误删正常数据）
    @Delete("DELETE FROM album WHERE album_id = #{albumId} AND delete_at IS NOT NULL")
    int physicallyDeleteById(@Param("albumId") Long albumId);
}
