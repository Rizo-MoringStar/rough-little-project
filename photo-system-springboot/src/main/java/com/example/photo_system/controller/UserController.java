package com.example.photo_system.controller;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.github.pagehelper.PageInfo;

import cn.hutool.poi.excel.ExcelReader;
import cn.hutool.poi.excel.ExcelUtil;
import cn.hutool.poi.excel.ExcelWriter;
import jakarta.annotation.Resource;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;

import java.net.URLEncoder;

import com.example.photo_system.common.Result;
import com.example.photo_system.service.UserService;
import com.example.photo_system.entity.User;


@RestController
@RequestMapping("/user") 
public class UserController {
    @Resource
    UserService userService;
    
    @GetMapping("/getallusers")
    public Result getAllUsers() {
        List<User> usersList = userService.getAllUsersService();
        return Result.success(usersList);
    }
    //PageNumber是第几页，PageSize是每页多少条数据
    //
    @GetMapping("/selectPage")
    public Result selectPage(@RequestParam(defaultValue="1") Integer pageNum, 
                             @RequestParam(defaultValue="10") Integer pageSize
                             ) {
        PageInfo<User>pageinfo= userService.selectPage(pageNum, pageSize);
        return Result.success(pageinfo);
    }
    // 当你使用 PageHelper 进行分页时，PageInfo 对象包含了很多字段，其中就包括：
    // list —— 当前页的数据列表（有时叫 records，但 PageHelper 默认是 list）
    // total —— 总记录数
    // 其他分页信息，如 pageNum、pageSize、pages 等
    @GetMapping("/selectUserByName")
    public Result selectUserByName(@RequestParam(defaultValue = "1") Integer pageNum,
                                   @RequestParam(defaultValue = "10") Integer pageSize,
                                   @RequestParam(required = false) String name) {
        PageInfo<User> pageInfo = userService.selectUserByNamePage(pageNum, pageSize, name);
        return Result.success(pageInfo);  // 直接返回 PageInfo，前端可直接用 res.data.list 和 res.data.total
    }

    @PostMapping("/add")
    public Result add(@RequestBody User user){//@RequestBody 接收前端传来的json参数
        userService.add(user);
        return Result.success();
    }
    @PutMapping("/update")
    public Result update(@RequestBody User user){//@RequestBody 接收前端传来的json参数
        userService.update(user);
        return Result.success();
    }

    @DeleteMapping("/delete/{userId}")
    public Result delete(@PathVariable Long userId){   //@PathVariable 用来接收前端的路径参数
        userService.deleteById(userId);
        return Result.success();
    }
    @DeleteMapping("/deleteBatch")
    public Result deleteBatch(@RequestBody List<User> list){
        userService.deleteBatch(list);
        return Result.success();
    }
    @GetMapping("/export")
    public void exportData(User user, HttpServletResponse response)throws Exception{
        //1，拿到所有数据
        List<User>list=userService.getAllUsersService();
        //2，构建writer对象
        ExcelWriter writer=ExcelUtil.getWriter(true);
        //3，设置中文表头
        writer.addHeaderAlias("userId", "编号");
        writer.addHeaderAlias("userName","账号名");
        writer.addHeaderAlias("password","密码");
        writer.addHeaderAlias("nickName","账号昵称");
        writer.addHeaderAlias("role","身份");
        writer.addHeaderAlias("avatar","头像");
        //只写出有表头的数据
        writer.setOnlyAlias(true);
        //4，写出数据到writer
        writer.write(list);
        //5，设置输出的文件名称和输出流的头部信息
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=utf-8");
        String fileName=URLEncoder.encode("用户信息",StandardCharsets.UTF_8);
        response.setHeader("Content-Disposition", "attachment;filename="+fileName+".xlsx");
        //6，写出输出流，并关闭writer
        ServletOutputStream os=response.getOutputStream();
        writer.flush(os);
        writer.close();
        os.close();
    }
    @PostMapping("/import")
    public Result importData(MultipartFile file)throws Exception{
        //1，拿到数据流，并构建reader
        InputStream inputStream=file.getInputStream();
        ExcelReader reader=ExcelUtil.getReader(inputStream);
        //2，通过reader获取excel的数据
        reader.addHeaderAlias("编号", "userId");
        reader.addHeaderAlias("账号名","userName");
        reader.addHeaderAlias("密码","password");
        reader.addHeaderAlias("账号昵称","nickName");
        reader.addHeaderAlias("身份","role");
        reader.addHeaderAlias("头像","avatar");
        List<User>list=reader.readAll(User.class);
        //3，将数据库写到数据库
        for(User user:list){
            userService.add(user);
        }
        return Result.success();
    }
    @PostMapping("/updatapassword")
    public Result updataPassword(@RequestBody User user) {

        userService.updatePassword(user);
        return Result.success();
    }
}
