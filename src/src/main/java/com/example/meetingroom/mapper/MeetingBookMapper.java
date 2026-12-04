package com.example.meetingroom.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.meetingroom.entity.MeetingBook;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 预定 Mapper —— 核心业务表的数据访问
 */
@Mapper
public interface MeetingBookMapper extends BaseMapper<MeetingBook> {

    /**
     * 冲突查询
     *
     * 判断条件：同一 room_id 下存在状态有效的记录，
     * 且 已有记录.start_time < 新预定.end_time  AND  已有记录.end_time > 新预定.start_time
     *
     * 有效状态：0 待审核、1 审核通过（由 StatusCode.BookingStatus.isOccupying 定义）
     *
     * @param roomId       会议室 id
     * @param startTime    新预定开始时间
     * @param endTime      新预定结束时间
     * @param excludeId    需要排除的预定 id（审核时排除自身，提交时传 null）
     * @return 冲突记录数量，>0 表示有冲突
     *
     * 说明：room_id + start_time 联合索引（见建表 SQL）可加速此查询
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM meeting_book " +
            "WHERE room_id = #{roomId} " +
            " AND status IN (0, 1) " +
            " AND start_time &lt; #{endTime} " +
            " AND end_time &gt; #{startTime} " +
            "<if test='excludeId != null'>" +
            " AND id != #{excludeId}" +
            "</if>" +
            "</script>")
    int countConflict(@Param("roomId") Long roomId,
                      @Param("startTime") LocalDateTime startTime,
                      @Param("endTime") LocalDateTime endTime,
                      @Param("excludeId") Long excludeId);

    /**
     * 用户查看本人预定（关联会议室名称与位置），分页
     */
    @Select("SELECT b.id, b.user_id, b.room_id, b.start_time, b.end_time, b.purpose, " +
            "b.participant_num, b.status, b.audit_msg, b.audit_time, b.create_time, b.notified, " +
            "b.attachment_name, " +
            "r.room_name AS roomName, r.location AS location " +
            "FROM meeting_book b LEFT JOIN meeting_room r ON b.room_id = r.id " +
            "WHERE b.user_id = #{userId} " +
            "ORDER BY b.create_time DESC")
    IPage<MeetingBook> selectMyBooks(Page<?> page, @Param("userId") Long userId);

    /**
     * 管理员查看全部预定（关联用户信息），分页
     */
    @Select("SELECT b.id, b.user_id, b.room_id, b.start_time, b.end_time, b.purpose, " +
            "b.participant_num, b.status, b.audit_msg, b.audit_time, b.create_time, b.notified, " +
            "b.attachment_name, u.username AS username, r.room_name AS roomName " +
            "FROM meeting_book b " +
            "LEFT JOIN user u ON b.user_id = u.id " +
            "LEFT JOIN meeting_room r ON b.room_id = r.id " +
            "ORDER BY b.create_time DESC")
    IPage<MeetingBook> selectAllBooks(Page<?> page);

    /**
     * 查询指定会议室、指定日期的占用时段（用于日历视图）
     * 只统计有效占用状态
     */
    @Select("SELECT id, user_id, room_id, start_time, end_time, purpose, participant_num, status, notified " +
            "FROM meeting_book " +
            "WHERE room_id = #{roomId} AND status IN (0, 1) " +
            " AND start_time >= #{dayStart} AND start_time <= #{dayEnd} " +
            "ORDER BY start_time")
    List<MeetingBook> selectDaySchedule(@Param("roomId") Long roomId,
                                        @Param("dayStart") LocalDateTime dayStart,
                                        @Param("dayEnd") LocalDateTime dayEnd);

    /**
     * 拓展功能1：查询本人未读的审核结果通知
     * 状态为已通过/已驳回（1/2）且 notified=0
     */
    @Select("SELECT b.id, b.room_id, b.start_time, b.end_time, b.status, " +
            "b.audit_msg, b.audit_time, r.room_name AS roomName " +
            "FROM meeting_book b LEFT JOIN meeting_room r ON b.room_id = r.id " +
            "WHERE b.user_id = #{userId} AND b.status IN (1, 2) AND b.notified = 0 " +
            "ORDER BY b.audit_time DESC")
    List<MeetingBook> selectUnreadNotices(@Param("userId") Long userId);

    /**
     * 拓展功能8：统计用户最近 N 天的取消次数（用于频繁取消限制）
     */
    @Select("SELECT COUNT(*) FROM meeting_book " +
            "WHERE user_id = #{userId} AND status = 3 " +
            " AND audit_time >= #{since}")
    int countRecentCancels(@Param("userId") Long userId, @Param("since") LocalDateTime since);

    /**
     * 统计各会议室的有效预定次数（一条 SQL 聚合，避免 N+1 查询）
     * 用于 ECharts 使用统计：按 room_id 分组
     */
    @Select("SELECT room_id AS roomId, COUNT(*) AS cnt FROM meeting_book " +
            "WHERE status IN (0, 1, 4) GROUP BY room_id")
    List<java.util.Map<String, Object>> countGroupByRoom();
}
