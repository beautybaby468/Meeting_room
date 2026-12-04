package com.example.meetingroom.interceptor;

import com.example.meetingroom.common.StatusCode;
import com.example.meetingroom.entity.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 登录拦截器（登录认证、会话保持、登录拦截、防止越权）
 *
 * 拦截规则在 WebConfig 中配置：
 *   - 未登录访问受限页面 -> 跳转登录页
 *   - 普通用户访问 /admin/** -> 拒绝（权限不足）
 */
@Component
public class LoginInterceptor implements HandlerInterceptor {

    /** 当前登录用户在 Session 中的 key */
    public static final String SESSION_USER = "loginUser";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) throws Exception {
        // 使用 getSession(false)：未登录时不创建空 Session，避免资源浪费
        HttpSession session = request.getSession(false);
        User user = (session == null) ? null : (User) session.getAttribute(SESSION_USER);
        String uri = request.getRequestURI();

        // ① 未登录：跳转登录页
        if (user == null) {
            response.sendRedirect("/login");
            return false;
        }

        // ② 访问管理员路径：校验角色，普通用户拒绝
        if (uri.startsWith("/admin/") && user.getRole() != StatusCode.Role.ADMIN.getCode()) {
            response.sendRedirect("/403");
            return false;
        }

        return true;
    }
}
