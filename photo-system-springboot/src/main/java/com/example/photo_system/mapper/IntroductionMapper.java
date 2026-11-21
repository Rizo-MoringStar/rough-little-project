package com.example.photo_system.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import com.example.photo_system.entity.Introduction;

@Mapper
public interface IntroductionMapper {

    @Select("SELECT * FROM introduction")
    List<Introduction> getAllIntroduction();

    @Select("<script>" +
            "SELECT * FROM introduction" +
            "<where>" +
            "   <if test=\"title != null and title != ''\">" +
            "       AND title LIKE CONCAT('%', #{title}, '%')" +
            "   </if>" +
            "</where>" +
            "</script>")
    List<Introduction> selectByTitle(@Param("title") String title);

    @Select("SELECT * FROM introduction WHERE introduction_id = #{id}")
    Introduction selectByIntroductionId(@Param("id") Long id);

    @Select("SELECT * FROM introduction WHERE user_id = #{userId} ORDER BY create_time DESC")
    List<Introduction> selectByUserId(@Param("userId") Long userId);

    @Select("SELECT * FROM introduction ORDER BY create_time DESC LIMIT #{count}")
    List<Introduction> selectLatest(@Param("count") int count);

    @Insert("INSERT INTO introduction(user_id, title, content, img, create_time) " +
            "VALUES(#{userId}, #{title}, #{content}, #{img}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "introductionId")
    int addIntroduction(Introduction introduction);

    @Update("UPDATE introduction SET user_id = #{userId}, title = #{title}, content = #{content}, " +
            "img = #{img}, create_time = #{createTime} WHERE introduction_id = #{introductionId}")
    int updateIntroduction(Introduction introduction);

    @Update("UPDATE introduction SET title = #{title} WHERE introduction_id = #{id}")
    int updateTitle(@Param("id") Long id, @Param("title") String title);

    @Update("UPDATE introduction SET img = #{img} WHERE introduction_id = #{id}")
    int updateImg(@Param("id") Long id, @Param("img") String img);

    @Delete("DELETE FROM introduction WHERE introduction_id = #{id}")
    int deleteIntroduction(@Param("id") Long introductionId);
}
