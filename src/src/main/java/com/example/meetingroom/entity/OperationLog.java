package com.example.meetingroom.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 操作日志实体（拓展功能7：记录操作人、操作类型、操作时间）
 */
@Data
@TableName("operation_log")
public class OperationLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 操作人 id */
    @TableField("user_id")
    private Long userId;

    /** 操作人用户名 */
    @TableField("username")
    private String username;

    /** 操作类型：如 LOGIN / BOOK_SUBMIT / BOOK_APPROVE */
    @TableField("operation_type")
    private String operationType;

    /** 操作描述 */
    private String description;

    /** 操作时间 */
    @TableField("operation_time")
    private LocalDateTime operationTime;

    /** 关联用户名（展示用） */
    @TableField(exist = false)
    private String realName;
}
