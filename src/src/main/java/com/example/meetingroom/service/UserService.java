package com.example.meetingroom.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.meetingroom.dto.RegisterDTO;
import com.example.meetingroom.entity.User;

/**
 * 用户业务接口
 */
public interface UserService extends IService<User> {

    /** 注册 */
    void register(RegisterDTO dto);

    /** 登录，返回用户信息；密码错误返回 null */
    User login(String username, String password);

    /** 根据用户名查询 */
    User getByUsername(String username);

    /** 修改个人资料 */
    void updateProfile(Long userId, String realName, String phone);

    // ===== 拓展功能5：密保找回 + 头像 =====
    /** 设置密保问题和答案 */
    void setSecurityQuestion(Long userId, String question, String answer);

    /** 校验密保答案是否正确 */
    boolean checkSecurityAnswer(String username, String question, String answer);

    /** 通过密保重置密码 */
    void resetPasswordBySecurity(String username, String answer, String newPassword);

    /** 上传/更新头像 */
    void updateAvatar(Long userId, byte[] data, String type);
}
