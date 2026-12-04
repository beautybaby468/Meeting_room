package com.example.meetingroom.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.meetingroom.dto.BookingDTO;
import com.example.meetingroom.entity.MeetingBook;

import java.time.LocalDate;
import java.util.List;

/**
 * 预定业务接口（核心业务）
 */
public interface MeetingBookService extends IService<MeetingBook> {

    /** 提交预定申请（含冲突校验） */
    void submitBooking(Long userId, BookingDTO dto);

    /** 用户查看本人预定（分页） */
    IPage<MeetingBook> myBooks(Long userId, Integer page, Integer size);

    /** 管理员查看全部预定（分页） */
    IPage<MeetingBook> allBooks(Integer page, Integer size);

    /** 取消预定（仅未开始、且是本人） */
    void cancel(Long bookId, Long userId);

    /** 审核通过（含二次冲突校验） */
    void approve(Long bookId, String auditMsg);

    /** 审核驳回 */
    void reject(Long bookId, String auditMsg);

    /** 查询某会议室某天的占用时段（日历视图） */
    List<MeetingBook> daySchedule(Long roomId, LocalDate date);

    /** 定时任务：将已结束的通过状态预定改为已完成 */
    int finishExpiredBookings();

    // ===== 拓展功能1：站内通知（审核结果）=====
    /** 查询本人的审核结果通知（已审核且未通知的记录） */
    List<MeetingBook> unreadNotices(Long userId);

    /** 将通知标记为已读 */
    void markNotified(Long bookId);

    // ===== 拓展功能8：频繁取消限制 =====
    /** 统计用户最近 N 天内的取消次数 */
    int countRecentCancels(Long userId, int days);

    /** 统计各会议室有效预定次数（GROUP BY 一条 SQL，避免 N+1） */
    java.util.Map<Long, Integer> countGroupByRoom();
}
