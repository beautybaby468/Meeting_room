package com.example.meetingroom.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 会议室实体类，对应数据库 meeting_room 表
 */
@Data
@TableName("meeting_room")
public class MeetingRoom {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 会议室名称 */
    @TableField("room_name")
    private String roomName;

    /** 容纳人数 */
    private Integer capacity;

    /** 所在位置 */
    private String location;

    /** 可用设备（投影仪、麦克风、视频会议终端等） */
    private String equipment;

    /** 状态：0-停用，1-启用（停用不参与预定） */
    private Integer status;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    @TableField("create_time")
    private LocalDateTime createTime;
}
