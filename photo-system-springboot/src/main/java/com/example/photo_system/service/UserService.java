package com.example.photo_system.service;

import java.util.List;

import com.example.photo_system.entity.User;
import com.github.pagehelper.PageInfo;

public interface UserService {

    public List<User> getAllUsersService();

    public PageInfo<User> selectPage(Integer pageNum, Integer pageSize);

    public PageInfo<User> selectUserByNamePage(Integer pageNum, Integer pageSize, String name);

    public void add(User user);

    public void update(User user);

    public void deleteById(Long userId);

    public void deleteBatch(List<User> list);

    public void register(User user);

    public void updatePassword(User user);

    

}
