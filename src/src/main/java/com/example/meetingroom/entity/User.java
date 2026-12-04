package com.example.meetingroom.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户实体类，对应数据库 user 表
 *
 * 字段与表一一对应（下划线命名由 MyBatis-Plus 自动转驼峰）：
 *   real_name -> realName, create_time -> createTime
 */
@Data
@TableName("user")
public class User {

    /** 主键，自增 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户名（登录账号，唯一） */
    private String username;

    /** 密码（BCrypt 加密后存储，绝不存明文） */
    private String password;

    /** 真实姓名 */
    @TableField("real_name")
    private String realName;

    /** 联系电话 */
    private String phone;

    /** 角色：0-普通用户，1-管理员 */
    private Integer role;

    /** 账号状态：0-禁用，1-正常 */
    private Integer status;

    /** 创建时间 */
    @TableField("create_time")
    private LocalDateTime createTime;

    // ===== 拓展功能5：密保找回 + 头像上传 =====

    /** 密保问题（拓展功能5：密码找回） */
    @TableField("security_question")
    private String securityQuestion;

    /** 密保答案（建议加密存储，这里用小写去空格后存 MD5） */
    @TableField("security_answer")
    private String securityAnswer;

    /** 用户头像（BLOB，拓展功能5） */
    @TableField("avatar")
    private byte[] avatar;

    /** 头像文件类型 */
    @TableField("avatar_type")
    private String avatarType;
}
