package com.example.photo_system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@NoArgsConstructor 
@TableName("user")
public class User {
    @TableId (value = "user_id",type = IdType.AUTO)
    private Long userId;
    @TableField ("user_name")
    private String userName;
    @TableField ("password")
    private String password;
    @TableField ("nick_name")
    private String nickName;
    @TableField ("email")
    private String email;
    @TableField ("avatar")
    private String avatar;
    @TableField ("role")
    private String role;

    private String token;
    private String newpassword;
    private String confirmpassword;
}
