package com.example.meetingroom.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.meetingroom.common.BusinessException;
import com.example.meetingroom.common.StatusCode;
import com.example.meetingroom.dto.BookingDTO;
import com.example.meetingroom.entity.MeetingBook;
import com.example.meetingroom.entity.MeetingRoom;
import com.example.meetingroom.mapper.MeetingBookMapper;
import com.example.meetingroom.mapper.MeetingRoomMapper;
import com.example.meetingroom.service.MeetingBookService;
import com.example.meetingroom.config.BusinessProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * 预定业务实现 —— 整个项目的核心
 *
 * ★ 关键设计（对应任务书的硬性要求）：
 *   1. 冲突校验由后端独立完成，不依赖前端时间控件
 *   2. 提交、审核两个环节各校验一次，共用 checkConflict 方法
 *   3. 校验与写操作在同一事务内，保证原子性
 *   4. 参会人数、时间范围等业务参数从配置文件读取，不写死
 */
@Service
public class MeetingBookServiceImpl extends ServiceImpl<MeetingBookMapper, MeetingBook>
        implements MeetingBookService {

    @Autowired
    private MeetingRoomMapper roomMapper;

    /** 业务参数：会议室容量上限（配置文件） */
    @Value("${business.max-capacity:500}")
    private int maxCapacity;

    /** 拓展功能8：每周最多取消次数 */
    @Value("${business.max-cancels-per-week:3}")
    private int maxCancelsPerWeek;

    /** 可选时段与步长 */
    @Autowired
    private BusinessProperties businessProperties;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitBooking(Long userId, BookingDTO dto) {
        // ⓪ 拓展功能8：提交前先校验频繁取消次数——最近7天取消达上限则不允许再预定
        int recentCancels = countRecentCancels(userId, 7);
        if (recentCancels >= maxCancelsPerWeek) {
            throw new BusinessException("您最近7天已取消 " + recentCancels
                    + " 次预定，达到限制（" + maxCancelsPerWeek
                    + "次），暂时无法提交新的预定");
        }

        // ① 基础时间校验：结束必须晚于开始，且不能早于当前时间
        validateTime(dto.getStartTime(), dto.getEndTime());

        // ② 会议室校验：存在、启用状态、人数不超限
        MeetingRoom room = roomMapper.selectById(dto.getRoomId());
        if (room == null) {
            throw new BusinessException("会议室不存在");
        }
        if (room.getStatus() == null || room.getStatus() != StatusCode.RoomStatus.ENABLED.getCode()) {
            throw new BusinessException("该会议室已停用，无法预定");
        }
        if (dto.getParticipantNum() > room.getCapacity()) {
            throw new BusinessException("参会人数超过会议室容量（" + room.getCapacity() + "人）");
        }
        if (dto.getParticipantNum() > maxCapacity) {
            throw new BusinessException("参会人数超过系统上限（" + maxCapacity + "人）");
        }

        // ③ ★ 第一道冲突校验（提交环节）
        if (checkConflict(dto.getRoomId(), dto.getStartTime(), dto.getEndTime(), null)) {
            throw new BusinessException("该时间段已被预定，请选择其他时间");
        }

        // ④ 保存预定，状态为待审核
        MeetingBook book = new MeetingBook();
        book.setUserId(userId);
        book.setRoomId(dto.getRoomId());
        book.setStartTime(dto.getStartTime());
        book.setEndTime(dto.getEndTime());
        book.setPurpose(dto.getPurpose());
        book.setParticipantNum(dto.getParticipantNum());
        book.setStatus(StatusCode.BookingStatus.PENDING.getCode());
        book.setCreateTime(LocalDateTime.now());

        // ⑤ 拓展功能4：附件上传（存数据库 BLOB，限制 5MB）
        if (dto.getAttachmentFile() != null && !dto.getAttachmentFile().isEmpty()) {
            try {
                if (dto.getAttachmentFile().getSize() > 5 * 1024 * 1024) {
                    throw new BusinessException("附件大小不能超过 5MB");
                }
                book.setAttachment(dto.getAttachmentFile().getBytes());
                book.setAttachmentName(dto.getAttachmentFile().getOriginalFilename());
            } catch (java.io.IOException e) {
                throw new BusinessException("附件读取失败");
            }
        }

        // 站内通知初始为未通知
        book.setNotified(0);
        baseMapper.insert(book);
    }

    /**
     * 冲突校验核心方法（提交与审核共用）
     *
     * 条件：同 room_id 下存在有效状态（0待审核/1通过）记录，且时间区间重叠：
     *   已有.start < 新.end  AND  已有.end > 新.start
     *
     * @param excludeId 需要排除的预定 id（审核时排除自身，提交时传 null）
     */
    private boolean checkConflict(Long roomId, LocalDateTime start, LocalDateTime end, Long excludeId) {
        int count = baseMapper.countConflict(roomId, start, end, excludeId);
        return count > 0;
    }

    /** 时间合法性校验（后端独立校验，防止构造非法参数） */
    private void validateTime(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null) {
            throw new BusinessException("开始时间和结束时间不能为空");
        }
        if (!end.isAfter(start)) {
            throw new BusinessException("结束时间必须晚于开始时间");
        }
        if (start.isBefore(LocalDateTime.now())) {
            throw new BusinessException("不能预定过去的时间");
        }
        // 业务参数：08:00–20:00时段校验
        BusinessProperties.TimeRange range = businessProperties.getTimeRange();
        if (range != null && range.getStart() != null && range.getEnd() != null) {
            LocalTime dayStart = LocalTime.parse(range.getStart());
            LocalTime dayEnd = LocalTime.parse(range.getEnd());
            LocalTime s = start.toLocalTime();
            LocalTime e = end.toLocalTime();
            // 结束时间允许正好等于 20:00；开始时间不得早于 08:00
            if (s.isBefore(dayStart) || e.isAfter(dayEnd) || e.equals(dayStart)) {
                throw new BusinessException("预定时间须在 " + range.getStart() + "–" + range.getEnd() + " 之间");
            }
        }
        // 步长对齐校验（如 30 分钟），0 表示不限制
        Integer step = businessProperties.getTimeStep();
        if (step != null && step > 0) {
            if (start.getMinute() % step != 0 || end.getMinute() % step != 0) {
                throw new BusinessException("起止时间须按 " + step + " 分钟对齐");
            }
        }
    }

    @Override
    public IPage<MeetingBook> myBooks(Long userId, Integer page, Integer size) {
        return baseMapper.selectMyBooks(new Page<>(page, size), userId);
    }

    @Override
    public IPage<MeetingBook> allBooks(Integer page, Integer size) {
        return baseMapper.selectAllBooks(new Page<>(page, size));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long bookId, Long userId) {
        MeetingBook book = baseMapper.selectById(bookId);
        if (book == null) {
            throw new BusinessException("预定记录不存在");
        }
        // 越权防护：只能取消本人的预定（强制校验 userId，忽略前端传参）
        if (!book.getUserId().equals(userId)) {
            throw new BusinessException("无权取消他人的预定");
        }
        // 只能取消未开始的预定
        if (!book.getStartTime().isAfter(LocalDateTime.now())) {
            throw new BusinessException("已开始的预定无法取消");
        }
        int st = book.getStatus();
        if (st != StatusCode.BookingStatus.PENDING.getCode()
                && st != StatusCode.BookingStatus.APPROVED.getCode()) {
            throw new BusinessException("当前状态无法取消");
        }
        
        book.setStatus(StatusCode.BookingStatus.CANCELLED.getCode());
        book.setAuditTime(LocalDateTime.now()); // 记录取消时间，供取消次数统计
        baseMapper.updateById(book);
    }

    // 审核功能 
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(Long bookId, String auditMsg) {
        MeetingBook book = baseMapper.selectById(bookId);
        if (book == null) {
            throw new BusinessException("预定记录不存在");
        }
        if (book.getStatus() != StatusCode.BookingStatus.PENDING.getCode()) {
            throw new BusinessException("只有待审核的预定才能通过");
        }
        // ④第二道冲突校验（审核环节），排除自身记录
        //    防止提交通过后、审核前被其他预定抢占同一时段
        if (checkConflict(book.getRoomId(), book.getStartTime(), book.getEndTime(), book.getId())) {
            throw new BusinessException("该时段已存在其他有效预定，无法通过");
        }
        book.setStatus(StatusCode.BookingStatus.APPROVED.getCode());
        book.setAuditMsg(auditMsg);
        book.setAuditTime(LocalDateTime.now());
        baseMapper.updateById(book);
    }

    // 审核驳回功能
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reject(Long bookId, String auditMsg) {
        MeetingBook book = baseMapper.selectById(bookId);
        if (book == null) {
            throw new BusinessException("预定记录不存在");
        }
        if (book.getStatus() != StatusCode.BookingStatus.PENDING.getCode()) {
            throw new BusinessException("只有待审核的预定才能驳回");
        }
        if (auditMsg == null || auditMsg.isBlank()) {
            throw new BusinessException("驳回时必须填写理由");
        }
        book.setStatus(StatusCode.BookingStatus.REJECTED.getCode());
        book.setAuditMsg(auditMsg);
        book.setAuditTime(LocalDateTime.now());
        baseMapper.updateById(book);
    }

    // 日程表 
    @Override
    public List<MeetingBook> daySchedule(Long roomId, LocalDate date) {
        LocalDateTime dayStart = date.atStartOfDay();
        LocalDateTime dayEnd = date.atTime(LocalTime.MAX);
        return baseMapper.selectDaySchedule(roomId, dayStart, dayEnd);
    }

    // 自动完成 =====
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int finishExpiredBookings() {
        // 将已结束（end_time < now）且状态为"审核通过"的预定改为"已完成"
        LambdaQueryWrapper<MeetingBook> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MeetingBook::getStatus, StatusCode.BookingStatus.APPROVED.getCode())
               .lt(MeetingBook::getEndTime, LocalDateTime.now());
        MeetingBook update = new MeetingBook();
        update.setStatus(StatusCode.BookingStatus.COMPLETED.getCode());
        return baseMapper.update(update, wrapper);
    }

    // ===== 拓展功能1：站内通知 =====

    @Override
    public List<MeetingBook> unreadNotices(Long userId) {
        return baseMapper.selectUnreadNotices(userId);
    }

    @Override
    public void markNotified(Long bookId) {
        MeetingBook book = baseMapper.selectById(bookId);
        if (book != null) {
            book.setNotified(1);
            baseMapper.updateById(book);
        }
    }

    // ===== 拓展功能8：频繁取消限制 =====

    @Override
    public int countRecentCancels(Long userId, int days) {
        LocalDateTime since = LocalDateTime.now().minusDays(days);
        return baseMapper.countRecentCancels(userId, since);
    }

    @Override
    public java.util.Map<Long, Integer> countGroupByRoom() {
        java.util.Map<Long, Integer> result = new java.util.HashMap<>();
        for (java.util.Map<String, Object> row : baseMapper.countGroupByRoom()) {
            Object roomId = row.get("roomId");
            Object cnt = row.get("cnt");
            if (roomId != null && cnt != null) {
                result.put(((Number) roomId).longValue(), ((Number) cnt).intValue());
            }
        }
        return result;
    }
}
