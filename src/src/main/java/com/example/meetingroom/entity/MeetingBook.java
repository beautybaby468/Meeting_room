package com.example.meetingroom.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 预定订单实体类，对应数据库 meeting_book 表（核心业务表）
 *
 * 状态流转：0待审核 -> 1通过/2驳回；待审核或通过 -> 3取消；通过 -> 4已完成
 * 有效占用状态：0待审核、1通过（会占用会议室时段）
 */
@Data
@TableName("meeting_book")
public class MeetingBook {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 预定人 id */
    @TableField("user_id")
    private Long userId;

    /** 会议室 id */
    @TableField("room_id")
    private Long roomId;

    /** 开始时间 */
    @TableField("start_time")
    private LocalDateTime startTime;

    /** 结束时间 */
    @TableField("end_time")
    private LocalDateTime endTime;

    /** 会议用途 */
    private String purpose;

    /** 参会人数（不得超过会议室容量） */
    @TableField("participant_num")
    private Integer participantNum;

    /** 状态：0待审核、1通过、2驳回、3取消、4已完成 */
    private Integer status;

    /** 审核意见 / 驳回理由 */
    @TableField("audit_msg")
    private String auditMsg;

    /** 审核时间 */
    @TableField("audit_time")
    private LocalDateTime auditTime;

    /** 创建时间 */
    @TableField("create_time")
    private LocalDateTime createTime;

    // 附件上传（存数据库 BLOB）=====

    /** 会议方案附件内容 */
    @TableField("attachment")
    private byte[] attachment;

    /** 附件原始文件名 */
    @TableField("attachment_name")
    private String attachmentName;

    // 站内通知（审核结果通知申请人）=====

    /** 站内通知：0未通知，1已通知 */
    @TableField("notified")
    private Integer notified;

    /** 关联：预定人姓名 */
    @TableField(exist = false)
    private String username;

    /** 关联：会议室名称 */
    @TableField(exist = false)
    private String roomName;

    /** 关联：会议室位置 */
    @TableField(exist = false)
    private String location;
}
