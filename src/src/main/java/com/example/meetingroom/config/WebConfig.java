package com.example.meetingroom.config;

import com.example.meetingroom.interceptor.LoginInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置：注册登录拦截器、统一密码加密器
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private LoginInterceptor loginInterceptor;

    /**
     * 统一的 BCrypt 加密器（注册加密与登录校验必须使用同一实例配置）
     */
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginInterceptor)
                // 拦截所有请求
                .addPathPatterns("/**")
                // 排除无需登录即可访问的路径
                .excludePathPatterns(
                        "/",              // 首页（公告公开展示）
                        "/login",         // 登录页
                        "/doLogin",       // 登录提交
                        "/register",      // 注册页
                        "/doRegister",    // 注册提交
                        "/forgot",        // 找回密码页（拓展功能5）
                        "/forgot/**",     // 找回密码提交
                        "/403",           // 无权限提示页
                        "/error",         // 错误页
                        "/css/**",        // 静态资源
                        "/js/**",
                        "/webjars/**"
                        // /druid/** 不再放行：监控页含敏感 SQL 信息，必须登录后访问
                );
    }
}
