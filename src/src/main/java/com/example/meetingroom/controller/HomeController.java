package com.example.meetingroom.controller;

import com.example.meetingroom.common.StatusCode;
import com.example.meetingroom.entity.User;
import com.example.meetingroom.interceptor.LoginInterceptor;
import com.example.meetingroom.service.NoticeService;
import com.example.meetingroom.service.MeetingBookService;
import com.example.meetingroom.service.MeetingRoomService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.meetingroom.entity.MeetingBook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.SessionAttribute;

/**
 * 首页 Controller
 */
@Controller
public class HomeController {

    @Autowired
    private NoticeService noticeService;

    @Autowired
    private MeetingBookService bookService;

    @Autowired
    private MeetingRoomService roomService;

    /** 根路径：未登录跳登录页，已登录跳首页 */
    @GetMapping("/")
    public String index(jakarta.servlet.http.HttpSession session) {
        Object user = session.getAttribute(LoginInterceptor.SESSION_USER);
        return user == null ? "redirect:/login" : "redirect:/home";
    }

    /** 系统首页 */
    @GetMapping("/home")
    public String home(@SessionAttribute(LoginInterceptor.SESSION_USER) User user, Model model) {
        model.addAttribute("user", user);
        model.addAttribute("notices", noticeService.listShowNotices());
        boolean isAdmin = user.getRole() == StatusCode.Role.ADMIN.getCode();
        // isAdmin 已由 GlobalModelAdvice 全局注入，此处不再重复添加
        // 管理员工作台统计
        if (isAdmin) {
            LambdaQueryWrapper<MeetingBook> pending = new LambdaQueryWrapper<>();
            pending.eq(MeetingBook::getStatus, StatusCode.BookingStatus.PENDING.getCode());
            model.addAttribute("pendingCount", bookService.count(pending));
            model.addAttribute("roomCount", roomService.count());
            model.addAttribute("bookCount", bookService.count());
        }
        return "index";
    }

    /** 无权限提示页 */
    @GetMapping("/403")
    public String forbidden() {
        return "403";
    }
}
