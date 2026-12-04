package com.example.meetingroom.controller;

import com.example.meetingroom.common.BusinessException;
import com.example.meetingroom.dto.RegisterDTO;
import com.example.meetingroom.entity.User;
import com.example.meetingroom.interceptor.LoginInterceptor;
import com.example.meetingroom.service.UserService;
import com.example.meetingroom.service.OperationLogService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

/**
 * 用户 Controller：登录、注册、退出、个人资料
 */
@Controller
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private OperationLogService logService;

    /** 登录页 */
    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    /** 登录提交 */
    @PostMapping("/doLogin")
    public String doLogin(@RequestParam String username,
                          @RequestParam String password,
                          HttpSession session,
                          Model model) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            model.addAttribute("error", "用户名或密码不能为空");
            return "login";
        }
        User user;
        try {
            user = userService.login(username, password);
        } catch (BusinessException e) {
            model.addAttribute("error", e.getMessage());
            return "login";
        }
        if (user == null) {
            model.addAttribute("error", "用户名或密码错误");
            return "login";
        }
        // 登录成功，写入 Session
        session.setAttribute(LoginInterceptor.SESSION_USER, user);
        // 拓展功能7：记录登录日志
        logService.log(user.getId(), user.getUsername(), "LOGIN", "用户登录系统");
        return "redirect:/home";
    }

    /** 注册页 */
    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("registerDTO", new RegisterDTO());
        return "register";
    }

    /** 注册提交 */
    @PostMapping("/doRegister")
    public String doRegister(@Valid @ModelAttribute RegisterDTO dto,
                             BindingResult bindingResult,
                             Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("error", bindingResult.getFieldError().getDefaultMessage());
            return "register";
        }
        try {
            userService.register(dto);
        } catch (BusinessException e) {
            model.addAttribute("error", e.getMessage());
            return "register";
        }
        return "redirect:/login?registered";
    }

    /** 退出登录 */
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    /** 修改个人资料 */
    @PostMapping("/profile/update")
    public String updateProfile(@SessionAttribute(LoginInterceptor.SESSION_USER) User loginUser,
                                @RequestParam String realName,
                                @RequestParam String phone,
                                HttpSession session) {
        userService.updateProfile(loginUser.getId(), realName, phone);
        // 刷新 Session 中的用户信息
        User fresh = userService.getById(loginUser.getId());
        session.setAttribute(LoginInterceptor.SESSION_USER, fresh);
        return "redirect:/home?profileUpdated";
    }

    // ===== 拓展功能5：密保找回密码 =====

    /** 找回密码页 */
    @GetMapping("/forgot")
    public String forgotPage() {
        return "forgot";
    }

    /** 第一步：校验用户名与密保问题 */
    @PostMapping("/forgot/check")
    public String forgotCheck(@RequestParam String username,
                              @RequestParam String question,
                              @RequestParam String answer,
                              HttpSession session,
                              Model model) {
        try {
            if (!userService.checkSecurityAnswer(username, question, answer)) {
                model.addAttribute("error", "密保答案错误");
                return "forgot";
            }
            // 校验通过，把用户名存入 session 进入重置步骤
            session.setAttribute("forgotUsername", username);
            return "reset-password";
        } catch (BusinessException e) {
            model.addAttribute("error", e.getMessage());
            return "forgot";
        }
    }

    /** 第二步：重置密码 */
    @PostMapping("/forgot/reset")
    public String forgotReset(HttpSession session,
                              @RequestParam String answer,
                              @RequestParam String newPassword,
                              Model model) {
        String username = (String) session.getAttribute("forgotUsername");
        if (username == null) {
            return "redirect:/forgot";
        }
        try {
            userService.resetPasswordBySecurity(username, answer, newPassword);
            session.removeAttribute("forgotUsername");
            return "redirect:/login?resetOk";
        } catch (BusinessException e) {
            model.addAttribute("error", e.getMessage());
            return "reset-password";
        }
    }

    /** 设置/修改密保问题 */
    @PostMapping("/profile/security")
    public String setSecurity(@SessionAttribute(LoginInterceptor.SESSION_USER) User user,
                              @RequestParam String question,
                              @RequestParam String answer) {
        userService.setSecurityQuestion(user.getId(), question, answer);
        return "redirect:/home?securityOk";
    }

    // ===== 拓展功能5：头像上传与显示 =====

    /** 上传头像 */
    @PostMapping("/avatar/upload")
    public String uploadAvatar(@SessionAttribute(LoginInterceptor.SESSION_USER) User user,
                               @RequestParam("file") MultipartFile file,
                               HttpSession session) {
        try {
            if (file.isEmpty()) {
                return "redirect:/home?avatarError";
            }
            userService.updateAvatar(user.getId(), file.getBytes(), file.getContentType());
            User fresh = userService.getById(user.getId());
            session.setAttribute(LoginInterceptor.SESSION_USER, fresh);
            return "redirect:/home?avatarOk";
        } catch (Exception e) {
            return "redirect:/home?avatarError";
        }
    }

    /** 显示头像（供页面 <img src> 使用） */
    @GetMapping("/avatar/{id}")
    public ResponseEntity<byte[]> avatar(@PathVariable Long id) {
        User user = userService.getById(id);
        if (user == null || user.getAvatar() == null) {
            return ResponseEntity.notFound().build();
        }
        MediaType type = MediaType.IMAGE_PNG;
        if (user.getAvatarType() != null && user.getAvatarType().startsWith("image/")) {
            try {
                type = MediaType.parseMediaType(user.getAvatarType());
            } catch (Exception ignored) {
            }
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, type.toString())
                .body(user.getAvatar());
    }
}
