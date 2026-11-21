package com.example.photo_system.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import com.example.photo_system.entity.Video;

@Mapper 
public interface VideoMapper {

    //添加视频
    @Insert("INSERT INTO video(album_id,video_name,video_url,video_desc,upload_time,video_size_byte,width,height,delete_at,storage,extension) "+
            "VALUES(#{albumId},#{videoName},#{videoUrl},#{videoDesc},#{uploadTime},#{videoSizeByte},#{width},#{height},#{deleteAt},#{storage},#{extension})")
    @Options(useGeneratedKeys=true,keyProperty = "videoId")
    int addVideo(Video video); 

    //查询相册下的所有视频文件（按照上传时间倒叙）
    @Select("SELECT * FROM video "+
            "WHERE album_id = #{albumId} AND delete_at IS NULL "+
            "ORDER BY upload_time DESC")
    List<Video>selectAllVideo(@Param("albumId") Long albumId);        

    //按照视频名称模糊查询相册下的视频
    @Select("SELECT * FROM video "+
            "WHERE album_id = #{albumId} " +
            "AND video_name LIKE CONCAT('%',#{videoName},'%') "+
            "AND delete_at IS NULL "+
            "ORDER BY upload_time DESC")
    List<Video> selectByVideoName(@Param("albumId") Long albumId,
                                  @Param("videoName")String videoName);

    //按照videoId查询单个视频
    @Select("SELECT * FROM video WHERE video_id=#{videoId} AND delete_at IS NULL")
    Video selectByVideoId(@Param("videoId") Long videoId);

    //统计相册下的视频数量
    @Select("SELECT COUNT(*) FROM video WHERE album_id=#{albumId} AND delete_at IS NULL")
    int countVideoByAlbumId(@Param("albumId") Long albumId);

    //统计相册下视频占用总字节
    @Select("SELECT IFNULL(SUM(video_size_byte),0) FROM video "+
            "WHERE album_id=#{albumId} AND delete_at IS NULL")
    Long sumVideoSizeByAlbumId(@Param("albumId") Long albumId);

    /*
         回收站
    */
   //查寻删除的视频
    @Select("SELECT * FROM video "+
            "WHERE album_id=#{albumId} AND delete_at IS NOT NULL "+
            "ORDER BY delete_at DESC")
    List<Video>selectDeletedByAlbumId(@Param("albumId" )Long albumId);

    //按照id查寻一条已经软删除的视频
    @Select("SELECT * FROM video WHERE video_id=#{videoId} AND delete_at IS NOT NULL")
    Video selectDeletedByVideoId(@Param("videoId") Long videoId);

    //统计已删除视频数量
    @Select("SELECT COUNT(*) FROM video "+
            "WHERE album_id =#{albumId} AND delete_at IS NOT NULL")
    int countDeletedByAlbumId(@Param("albumId") Long albumId);

    /*
    恢复
    */
    //恢复单张照片
    @Update("UPDATE video set delete_at =NULL "+
            "WHERE video_id=#{videoId} AND delete_at IS NOT NULL")
    int restoreVideoId(@Param("videoId") Long videoId);

    //恢复某相册中所有软删除的视频
    @Update("UPDATE video SET delete_at = NULL "+
            "WHERE album_id=#{albumId} AND delete_at IS NOT NULL")
    int restoreAllVideoByAlbumId(@Param("albumId") Long albumId);

    /*
        彻底删除
    */
    //物理删除单张（只删除已经软删除的）
    @Delete("DELETE FROM video WHERE video_id=#{videoId} AND delete_at IS NOT NULL")
    int physicallyDeleteByVideoId(@Param("videoId") Long videoId);  
    
    //清空相册回收站
    @Delete("DELETE FROM video "+
            "WHERE album_id=#{albumId} AND delete_at IS NOT NULL")
    int deleteAllInRecycle(@Param("albumId") Long albumId);

    //删除整张相册时使用   
    @Delete("DELETE FROM video WHERE album_id=#{albumId}")
    int physicallyDeleteAllVideoByAlbumId(@Param("albumId") Long albumId);

    //软删除视频
    @Update("UPDATE video SET delete_at =NOW() "+
            "WHERE video_id =#{videoId} AND delete_at IS NULL")
    int softDeleteVideo(@Param("videoId") Long videoId);


    //软删除某相册下的所有照片（相册软删除时调用）
    @Update("UPDATE video SET delete_at = NOW() " +
            "WHERE album_id = #{albumId} AND delete_at IS NULL")
    int softDeleteAllByAlbumId(@Param("albumId") Long albumId);

}
