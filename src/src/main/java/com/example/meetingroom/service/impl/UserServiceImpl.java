package com.example.meetingroom.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.meetingroom.common.BusinessException;
import com.example.meetingroom.common.StatusCode;
import com.example.meetingroom.dto.RegisterDTO;
import com.example.meetingroom.entity.User;
import com.example.meetingroom.mapper.UserMapper;
import com.example.meetingroom.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 用户业务实现
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    /** 注入统一配置的加密器（见 WebConfig#passwordEncoder） */
    @Autowired
    private BCryptPasswordEncoder encoder;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(RegisterDTO dto) {
        // 用户名唯一校验
        if (getByUsername(dto.getUsername()) != null) {
            throw new BusinessException("用户名已存在");
        }
        User user = new User();
        user.setUsername(dto.getUsername());
        // 密码 BCrypt 加密存储，绝不存明文
        user.setPassword(encoder.encode(dto.getPassword()));
        user.setRealName(dto.getRealName());
        user.setPhone(dto.getPhone());
        user.setRole(StatusCode.Role.USER.getCode()); // 注册用户默认普通用户
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        // 拓展功能5：注册时可选填写密保（后续也可在个人中心设置）
        if (dto.getSecurityQuestion() != null && !dto.getSecurityQuestion().isBlank()) {
            user.setSecurityQuestion(dto.getSecurityQuestion());
            user.setSecurityAnswer(com.example.meetingroom.util.Md5Util.md5(dto.getSecurityAnswer()));
        }
        baseMapper.insert(user);
    }

    @Override
    public User login(String username, String password) {
        User user = getByUsername(username);
        if (user == null) {
            return null;
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException("账号已被禁用");
        }
        // BCrypt 校验密码
        if (!encoder.matches(password, user.getPassword())) {
            return null;
        }
        return user;
    }

    @Override
    public User getByUsername(String username) {
        return baseMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username));
    }

    @Override
    public void updateProfile(Long userId, String realName, String phone) {
        User user = baseMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setRealName(realName);
        user.setPhone(phone);
        baseMapper.updateById(user);
    }

    // ===== 拓展功能5：密保找回 + 头像 =====

    @Override
    public void setSecurityQuestion(Long userId, String question, String answer) {
        User user = baseMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (question == null || question.isBlank() || answer == null || answer.isBlank()) {
            throw new BusinessException("密保问题和答案不能为空");
        }
        user.setSecurityQuestion(question);
        user.setSecurityAnswer(com.example.meetingroom.util.Md5Util.md5(answer));
        baseMapper.updateById(user);
    }

    @Override
    public boolean checkSecurityAnswer(String username, String question, String answer) {
        User user = getByUsername(username);
        if (user == null || user.getSecurityQuestion() == null) {
            throw new BusinessException("用户不存在或未设置密保问题");
        }
        if (question == null || !question.equals(user.getSecurityQuestion())) {
            throw new BusinessException("密保问题不正确");
        }
        return com.example.meetingroom.util.Md5Util.md5(answer).equals(user.getSecurityAnswer());
    }

    @Override
    public void resetPasswordBySecurity(String username, String answer, String newPassword) {
        User user = getByUsername(username);
        if (user == null || user.getSecurityAnswer() == null) {
            throw new BusinessException("用户不存在或未设置密保问题");
        }
        if (!com.example.meetingroom.util.Md5Util.md5(answer).equals(user.getSecurityAnswer())) {
            throw new BusinessException("密保答案错误");
        }
        if (newPassword == null || newPassword.length() < 6) {
            throw new BusinessException("新密码至少 6 位");
        }
        user.setPassword(encoder.encode(newPassword));
        baseMapper.updateById(user);
    }

    @Override
    public void updateAvatar(Long userId, byte[] data, String type) {
        User user = baseMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setAvatar(data);
        user.setAvatarType(type);
        baseMapper.updateById(user);
    }
}
