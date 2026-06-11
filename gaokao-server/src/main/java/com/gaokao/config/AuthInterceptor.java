package com.gaokao.config;

import com.gaokao.common.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse resp, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(req.getMethod())) return true;

        String path = req.getRequestURI();
        // 公开接口
        if (path.startsWith("/api/user/login") || path.startsWith("/api/user/register")
            || path.startsWith("/api/university") || path.startsWith("/api/admission")
            || path.startsWith("/api/major") || path.startsWith("/api/volunteer/recommend")) {
            return true;
        }

        String auth = req.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            resp.setStatus(401);
            return false;
        }

        String token = auth.substring(7);
        Long uid = JwtUtil.getUserId(token);
        if (uid == null) { resp.setStatus(401); return false; }

        req.setAttribute("userId", uid);
        req.setAttribute("role", JwtUtil.getRole(token));

        // 管理员接口需要admin角色
        if (path.startsWith("/api/admin") && !"admin".equals(JwtUtil.getRole(token))) {
            resp.setStatus(403);
            return false;
        }
        return true;
    }
}
