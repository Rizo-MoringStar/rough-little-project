package com.example.photo_system.config;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.JWTVerifier;
import com.example.photo_system.entity.User;
import com.example.photo_system.exception.CustomerException;
import com.example.photo_system.service.AdminService;
import com.example.photo_system.utils.TokenUtils;

import cn.hutool.core.util.StrUtil;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class JWTInterceptor implements HandlerInterceptor {

    @Resource
    AdminService adminService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 放行跨域预检请求：OPTIONS 请求不带 token，必须放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // 优先从请求头拿 token，拿不到再从参数里拿一次
        String token = request.getHeader("token");
        if (StrUtil.isBlank(token)) {
            token = request.getParameter("token");
        }
        if (StrUtil.isBlank(token)) {
            throw new CustomerException("401", "未登录，请先登录");
        }

        User user;
        try {
            String audience = JWT.decode(token).getAudience().get(0);
            String userIdStr = audience.split("-")[0];
            Long userId = Long.parseLong(userIdStr);
            // ADMIN / GUEST 都按 userId 回查用户，避免角色拼写问题
            user = adminService.selectById(userId);
        } catch (Exception e) {
            throw new CustomerException("401", "token 无效或已过期");
        }

        if (user == null) {
            throw new CustomerException("401", "无操作权限");
        }

        try {
            JWTVerifier verifier = JWT.require(Algorithm.HMAC256(user.getPassword())).build();
            verifier.verify(token);
        } catch (Exception e) {
            throw new CustomerException("401", "无权限操作");
        }

        TokenUtils.setCurrentUser(user);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        TokenUtils.removeCurrentUser();
    }
}
