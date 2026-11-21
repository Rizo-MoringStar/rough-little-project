package com.example.photo_system.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import com.example.photo_system.entity.Notice;

@Mapper 
public interface NoticeMapper {
    //查询所有notice  按照时间倒序查询
    @Select("SELECT * FROM notice "+"ORDER BY create_time DESC")
    public List<Notice> selectAll();
    
    //title 模糊搜索
    @Select("SELECT * FROM notice " +
        "WHERE title LIKE CONCAT('%', #{title}, '%') " +
        "ORDER BY create_time DESC")
    public List<Notice> selectByTitle(@Param("title") String title);
    
    //notice 总数
    @Select("SELECT COUNT(*) FROM notice ")
    public int countNotice();
    
    @Insert("INSERT INTO notice(title, content, create_time) VALUES(#{title}, #{content}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "noticeId")
    public int addNotice(Notice notice);//这个 int 返回值表示 INSERT 语句影响了几行

    @Update("UPDATE notice SET title = #{title}, content = #{content}, create_time = #{createTime} " +
            "WHERE notice_id = #{noticeId}")
    int updateNotice(Notice notice);

    @Delete("DELETE FROM notice WHERE notice_id = #{noticeId} ")
    int deleteById(@Param("noticeId") Long noticeId);

    //按公告番号查询
    @Select("SELECT * FROM notice WHERE notice_id = #{id}")
    Notice selectByNoticeId(@Param("id") Long id);
}
 