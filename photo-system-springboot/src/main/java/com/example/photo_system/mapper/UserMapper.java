package com.example.photo_system.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import com.example.photo_system.entity.User;

@Mapper
public interface UserMapper {

    @Select("SELECT * FROM user")
    List<User> getAllUsers();

    @Select("<script>" +
            "SELECT * FROM user" +
            "<where>" +
            "   <if test='name != null and name != \"\"'>" +
            "       AND (user_name LIKE CONCAT('%', #{name}, '%') OR nick_name LIKE CONCAT('%', #{name}, '%'))" +
            "   </if>" +
            "</where>" +
            "</script>")
    List<User> getUsersByFuzzyName(@Param("name") String name);

    @Insert("INSERT INTO user (user_name, password, nick_name, email, role, avatar) " +
            "VALUES (#{userName}, #{password}, #{nickName}, #{email}, #{role}, #{avatar})")
    @Options(useGeneratedKeys = true, keyProperty = "userId", keyColumn = "user_id")
    int insertUser(User user);

    @Select("SELECT * FROM user WHERE user_name = #{userName}")
    User selectByUsername(@Param("userName") String userName);

    @Update("UPDATE user SET user_name = #{userName}, password = #{password}, " +
            "nick_name = #{nickName}, email = #{email}, role = #{role}, avatar = #{avatar} " +
            "WHERE user_id = #{userId}")
    int updateById(User user);

    @Delete("DELETE FROM user WHERE user_id = #{userId}")
    int deleteById(@Param("userId") Long userId);

    @Select("SELECT * FROM user WHERE user_id = #{userId}")
    User selectById(@Param("userId") Long userId);

    @Update("UPDATE user SET password = #{password} WHERE user_id = #{userId}")
    int updatePassword(@Param("userId") Long userId, @Param("password") String password);
}
