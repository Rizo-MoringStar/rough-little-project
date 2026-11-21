package com.example.photo_system.common;

import lombok.Data;
import lombok.NoArgsConstructor;

//前后端交互的结果类
@NoArgsConstructor
@Data
public class Result{
    private String code;
    private Object data;
    private String message;

    public static Result success(Object data) {
        Result result = new Result();
        result.setCode("200");//前端判断请求的依据
        result.setData(data);//返回给前端的数据
        result.setMessage("Success");//前端展示的提示信息
        return result;
    }
    public static Result success() {
        Result result = new Result();
        result.setCode("200");//前端判断请求的依据
        result.setMessage("Success-请求成功");//前端展示的提示信息
        return result;
    }
    public static Result error(String message) {
        Result result = new Result();
        result.setCode("500");//前端判断请求的依据
        result.setData(null);//返回给前端的数据
        result.setMessage(message);//前端展示的提示信息
        return result;
    }
    public static Result error(String code,String message) {
        Result result = new Result();
        result.setCode(code);//前端判断请求的依据
        result.setData(null);//返回给前端的数据
        result.setMessage(message);//前端展示的提示信息
        return result;
    }
}