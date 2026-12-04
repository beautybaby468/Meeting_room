package com.example.meetingroom.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 公告实体类，对应数据库 notice 表
 */
@Data
@TableName("notice")
public class Notice {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 标题 */
    private String title;

    /** 内容 */
    private String content;

    /** 发布人 id（管理员） */
    @TableField("publisher_id")
    private Long publisherId;

    /** 发布时间 */
    @TableField("publish_time")
    private LocalDateTime publishTime;

    /** 是否在首页展示：0-否，1-是 */
    @TableField("is_show")
    private Integer isShow;

    /** 关联：发布人姓名 */
    @TableField(exist = false)
    private String publisherName;
}
