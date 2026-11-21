package com.example.photo_system.service;

import com.example.photo_system.entity.User;

public interface AdminService {
    String admin(String name);
    
    User login(User user);

    void add(User user);

    void update(User user);

    void register(User user);

    User selectById(Long userId);   
}
