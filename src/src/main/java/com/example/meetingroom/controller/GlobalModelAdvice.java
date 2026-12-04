package com.example.meetingroom.controller;

import com.example.meetingroom.common.StatusCode;
import com.example.meetingroom.entity.User;
import com.example.meetingroom.interceptor.LoginInterceptor;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.ControllerAdvice;

/**
 * 全局模型注入：让每个页面都能拿到 isAdmin / currentUser，
 * 从而统一显示导航栏（管理员入口、消息中心、日历视图等）。
 */
@ControllerAdvice
public class GlobalModelAdvice {

    @ModelAttribute
    public void addGlobalAttributes(HttpSession session, org.springframework.ui.Model model) {
        User user = (User) session.getAttribute(LoginInterceptor.SESSION_USER);
        if (user != null) {
            model.addAttribute("isAdmin", user.getRole() == StatusCode.Role.ADMIN.getCode());
            model.addAttribute("currentUser", user);
        } else {
            model.addAttribute("isAdmin", false);
        }
    }
}
