package com.example.meetingroom.config;

import com.example.meetingroom.common.StatusCode;
import com.example.meetingroom.entity.User;
import com.example.meetingroom.mapper.UserMapper;
import com.example.meetingroom.util.Md5Util;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;

/**
 * 数据初始化器：应用启动时自动创建初始账号
 *
 * 用程序自身的 BCryptPasswordEncoder 生成密码，保证加密与校验方式完全一致，
 * 避免手工填写哈希值出错。初始账号存在时不重复创建。
 *
 * 初始账号：
 *   管理员 00000000 / 00000000（密保 0 / 0）
 *   管理员 admin / 123456
 *   普通用户 zhangsan / 123456
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Autowired
    private UserMapper userMapper;

    /** 注入统一配置的加密器（见 WebConfig#passwordEncoder） */
    @Autowired
    private BCryptPasswordEncoder encoder;

    @Override
    public void run(String... args) {
        // 主管理员账号（用户指定的工号账号）
        initUser("00000000", "00000000", "00000000", "00000000", "0", StatusCode.Role.ADMIN.getCode());
        initUser("admin", "系统管理员", "13800000000", "123456", null, StatusCode.Role.ADMIN.getCode());
        initUser("zhangsan", "张三", "13900000000", "123456", null, StatusCode.Role.USER.getCode());
    }

    /** 初始化账号（已存在则跳过） */
    private void initUser(String username, String realName, String phone,
                          String password, String securityAnswer, int role) {
        Long count = userMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>()
                        .eq(User::getUsername, username));
        if (count != null && count > 0) {
            return; // 已存在，跳过
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(encoder.encode(password)); // BCrypt 加密，与登录校验一致
        user.setRealName(realName);
        user.setPhone(phone);
        user.setRole(role);
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        // 密保问题与答案（答案用 MD5 存储，与找回密码逻辑一致）
        if (securityAnswer != null) {
            user.setSecurityQuestion("0");
            user.setSecurityAnswer(Md5Util.md5(securityAnswer));
        }
        userMapper.insert(user);
        log.info("已初始化账号: {}", username);  // 不打印密码，避免泄露
    }
}
