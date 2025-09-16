package com.example.projectmanager_system.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.example.projectmanager_system.util.JwtUtil;
import org.springframework.web.servlet.HandlerInterceptor;
//实现 JWT（JSON Web Token）认证拦截器，验证请求中的 token，确保用户已登录并具有访问权限
public class JwtInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 获取请求路径和方法
        String requestURI = request.getRequestURI();
        String method = request.getMethod();

        // 允许验证码、注册和登录请求通过
        if (requestURI.contains("/api/captcha") ||
                requestURI.contains("/api/verify-captcha") ||
                (requestURI.equals("/api/users") && method.equals("POST")) ||
                requestURI.contains("/api/users/login") ||
                requestURI.contains("/api/users/register")) {
            return true;
        }

        // 从请求头中获取token
        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);

            try {
                // 验证token是否过期
                if (JwtUtil.isTokenExpired(token)) {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.getWriter().write("Token has expired");
                    return false;
                }

                // 将用户信息存入请求属性
                String username = JwtUtil.extractUsername(token);
                request.setAttribute("username", username);

                return true;
            } catch (Exception e) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("Invalid token");
                return false;
            }
        }

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.getWriter().write("Authorization header required");
        return false;
    }
}
