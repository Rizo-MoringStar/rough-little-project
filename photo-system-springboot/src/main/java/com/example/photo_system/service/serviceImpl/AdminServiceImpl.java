package com.example.photo_system.service.serviceImpl;

import org.springframework.stereotype.Service;

import com.example.photo_system.entity.User;
import com.example.photo_system.exception.CustomerException;
import com.example.photo_system.mapper.UserMapper;
import com.example.photo_system.service.AdminService;
import com.example.photo_system.utils.TokenUtils;

import cn.hutool.core.util.StrUtil;
import jakarta.annotation.Resource;
@Service 
public class AdminServiceImpl implements AdminService {
    @Resource
    UserMapper userMapper;

    public String admin(String name){
        if("admin".equals(name)){
            return "欢迎管理员";
        }else{
            throw new CustomerException("账号错误"); 
        }
    }
    public User login(User user){
        User dbAdmin=userMapper.selectByUsername(user.getUserName());
        if(dbAdmin==null){
            throw new CustomerException("账号不存在");
        }
        if(!dbAdmin.getPassword().equals(user.getPassword())){
            throw new CustomerException("账号或密码错误");
        }
        //创建token并返回给前端
        String token=TokenUtils.createToken(dbAdmin.getUserId()+"-"+dbAdmin.getRole(),dbAdmin.getPassword());
        dbAdmin.setToken(token);
        //避免把密码明文返回给前端
        dbAdmin.setPassword(null);
        return dbAdmin;
    }

     public void add(User user){
        User dbuser=userMapper.selectByUsername(user.getUserName());
        //根据账号查询数据库，是否有重复
        if(dbuser !=null){
            throw new CustomerException("帐号重复");
        }
        //默认密码设置
        if (StrUtil.isBlank(user.getPassword())){
            user.setPassword("admin");
        }
        user.setRole("ADMIN");
        userMapper.insertUser(user);
    }
    public void update(User user){
        userMapper.updateById(user);
    }

    public void register(User user){
        User dbuser=userMapper.selectByUsername(user.getUserName());
        //根据账号查询数据库，是否有重复
        if(dbuser !=null){
            throw new CustomerException("帐号重复");
        }
        //默认密码设置
        if (StrUtil.isBlank(user.getPassword())){
            user.setPassword("123456");
        }
        user.setRole("GUEST");
        user.setNickName(user.getUserName());
        userMapper.insertUser(user);
    }
    public User selectById(Long userId){
        return userMapper.selectById(userId);
    }

}
