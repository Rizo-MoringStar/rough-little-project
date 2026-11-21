package com.example.photo_system.service.serviceImpl;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.photo_system.entity.User;
import com.example.photo_system.exception.CustomerException;
import com.example.photo_system.mapper.UserMapper;
import com.example.photo_system.service.UserService;
import com.example.photo_system.utils.TokenUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;

import cn.hutool.core.util.StrUtil;
import jakarta.annotation.Resource;

@Service
public class UserServiceImpl implements UserService{
 
    
    @Resource 
    UserMapper userMapper;
    
    public List<User> getAllUsersService(){
        return userMapper.getAllUsers();
    }
    
    public PageInfo<User> selectPage(Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<User>list= userMapper.getAllUsers();
        return PageInfo.of(list);
    }
    public PageInfo<User> selectUserByNamePage(Integer pageNum, Integer pageSize, String name) {
        // 1. 开启分页（必须紧跟在查询前）
        PageHelper.startPage(pageNum, pageSize);
        // 2. 执行模糊查询（此时会拦截 SQL 并自动添加 LIMIT 子句）
        List<User> list = userMapper.getUsersByFuzzyName(name); 
        // 3. 用 PageInfo 包装查询结果，并返回（PageInfo 包含总记录数、页码等）
        return new PageInfo<>(list);
    }
    public void add(User user){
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
        userMapper.insertUser(user);
    }
    public void update(User user){
        userMapper.updateById(user);
    }

    public void deleteById(Long userId){
        userMapper.deleteById(userId);
    }
    public void deleteBatch(List<User> list){
        for(User user:list){
            this.deleteById(user.getUserId());
        }
    }
    public void register(User user){
        this.add(user);
    }
    public void updatePassword(User user){
        //判断新密码和原密码是否一致
        if(!user.getNewpassword().equals(user.getConfirmpassword())){
            throw new CustomerException("500","两次修改的密码不一样");
        }
        //校验原密码是否正确
        User currentUser=TokenUtils.getCurrentUser();
        if(!user.getPassword().equals(currentUser.getPassword())){
            throw new CustomerException("500","原密码输入错误");
        }
        //开始更新密码
        User updataUser=userMapper.selectById(currentUser.getUserId());
        updataUser.setPassword(user.getNewpassword());
        userMapper.updateById(updataUser);
    }


    
}
