package com.example.photo_system.utils;

import com.auth0.jwt.algorithms.Algorithm;
import com.example.photo_system.entity.User;

import cn.hutool.core.date.DateUtil;

import java.util.Date;

import com.auth0.jwt.JWT;
public class TokenUtils {
    /** 保存当前请求的用户信息，key 是线程 */
    private static final ThreadLocal<User> CURRENT_USER = new ThreadLocal<>();
    public static void setCurrentUser(User user) {
        // System.out.println();
        // System.out.println("【set】线程=" + Thread.currentThread().getName() 
        //                + " user=" + (user == null ? "null" : user.getUserId()));
        // System.out.println();
        CURRENT_USER.set(user);
    }
    public static User getCurrentUser() {
        User u = CURRENT_USER.get();
        // System.out.println("【get】线程=" + Thread.currentThread().getName() 
        //                 + " user=" + (u == null ? "null" : u.getUserId())); 
        // System.out.println();
        return u;
    }
    public static void removeCurrentUser() {
        CURRENT_USER.remove();
    }
    //生成token
    public static String createToken(String data,String sign){
        return JWT.create().withAudience(data)//将uerId-role保存到token里面，作为载荷
                .withExpiresAt(DateUtil.offsetDay(new Date(),1))//1天后token过期
                .sign(Algorithm.HMAC256(sign));//以password做为token的密钥，HMAC256算法加成
    }
}
