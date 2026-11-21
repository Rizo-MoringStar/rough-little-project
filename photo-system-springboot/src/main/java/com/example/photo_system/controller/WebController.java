package com.example.photo_system.controller;

import java.util.HashMap;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.photo_system.common.Result;
import com.example.photo_system.entity.User;
import com.example.photo_system.service.AdminService;
import com.example.photo_system.service.UserService;

import jakarta.annotation.Resource;

@RestController
public class WebController {
    @Resource
    AdminService adminService;
    @Resource
    UserService userService;
    
    @GetMapping("/hello")
    public Result getHello() {
        HashMap<Object,Object>map=new HashMap<>();
        map.put("name","张三");
        return Result.success(map);
    }
    @GetMapping("/admin")
    public Result admin(String name) {
        String admin=adminService.admin(name);
        return Result.success(admin);
    }
    @PostMapping("/login")
    public Result login(@RequestBody User user){
        User dbAdmin= adminService.login(user);
        return Result.success(dbAdmin);
    }
    @PostMapping("/register")
    public Result register(@RequestBody User user){
        adminService.register(user);
        return Result.success();
    }
    
}

