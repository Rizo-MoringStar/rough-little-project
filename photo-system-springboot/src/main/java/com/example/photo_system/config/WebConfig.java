package com.example.photo_system.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import jakarta.annotation.Resource;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    @Resource
    private JWTInterceptor jwtInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry){
        registry.addInterceptor(jwtInterceptor)//向 Spring 容器注册一个拦截器实例
                .addPathPatterns("/**")//设置 需要拦截的请求路径
                .excludePathPatterns("/login","/register","/files/download/**");
                //从拦截列表中 排除 某些路径，即这些路径 不经过拦截器
    }
   
}

